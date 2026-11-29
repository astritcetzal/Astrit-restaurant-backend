package mx.edu.tecdesoftware.Astrit_restaurant_backend.domain.service;


import mx.edu.tecdesoftware.Astrit_restaurant_backend.domain.Product;
import mx.edu.tecdesoftware.Astrit_restaurant_backend.domain.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProductService {
    @Autowired
    private ProductRepository productRepository;

    public List<Product> getAll(){
        return productRepository.getAll();
    }
    public Optional<Product> getProduct(Integer productId){
        return productRepository.getProduct(productId);
    }
    public Optional<List<Product>> getByCategory(Integer categoryId){
        return productRepository.getByCategory(categoryId);
    }
    public Product save(Product product){
        // Buscamos si ya existe alguien con ese nombre
        Optional<Product> existingProduct = productRepository.getProductByName(product.getName());
        if (existingProduct.isPresent()) {
            //Si existee retornamos null o lanzamos una excepción para avisarle al controlador
            return null;
        }
        // Si no existe, lo guardamos normalmente
        return productRepository.save(product);
    }

    public boolean delete(int productoId){
        if(getProduct(productoId).isPresent()){
            productRepository.delete(productoId);
            return true;
        }else {
            return false;
        }
    }
    public Optional<Product> update(Integer productId, Product product) {
        return getProduct(productId).map(existing -> {
            product.setProductId(productId);
            return productRepository.save(product);
        });
    }
}
