package edu.campus.schoolswap.listing;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface ProductMapper {
    int insert(@Param("productId") String productId, @Param("sellerId") String sellerId,
               @Param("requestId") String requestId, @Param("requestFingerprint") String requestFingerprint,
               @Param("request") CreateListingRequest request);
    ProductRow findById(@Param("productId") String productId);
    ProductRow findByRequestId(@Param("sellerId") String sellerId, @Param("requestId") String requestId);
    ProductRow findByRequestIdForUpdate(@Param("sellerId") String sellerId, @Param("requestId") String requestId);
    List<ProductRow> search(@Param("keyword") String keyword, @Param("category") String category,
                            @Param("minPrice") BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice);
    int updateOwned(@Param("productId") String productId, @Param("sellerId") String sellerId,
                    @Param("request") UpdateListingRequest request);
    int setOwnedStatus(@Param("productId") String productId, @Param("sellerId") String sellerId,
                       @Param("status") int status);
    int takeDown(@Param("productId") String productId);
    int reserveForOrder(@Param("productId") String productId);
    int restoreReserved(@Param("productId") String productId);
    int markSold(@Param("productId") String productId);
}
