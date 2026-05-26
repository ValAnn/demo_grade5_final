package com.example.demo.mappers;

import com.example.demo.dto.ProductDTO;
import com.example.demo.entities.Product;
import org.mapstruct.Mapper;
import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    Product toEntity(ProductDTO dto);
    ProductDTO toDto(Product product);
    List<ProductDTO> toDtoList(List<Product> products);
}
