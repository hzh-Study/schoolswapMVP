package edu.campus.schoolswap.listing;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ProductImageMapper {
    int insert(@Param("imageId") String imageId, @Param("productId") String productId,
               @Param("relativePath") String relativePath, @Param("sortNo") int sortNo);
    List<ProductImageRow> findByProductId(@Param("productId") String productId);
}
