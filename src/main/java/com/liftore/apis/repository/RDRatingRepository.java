package com.liftore.apis.repository;

import com.liftore.apis.dto.rating.RDCountAndAvgRatingResponseDto;
import com.liftore.apis.dto.rating.RDCountSpecificRatingResponseDto;
import com.liftore.apis.dto.review.RDImageReviewResponseDto;
import com.liftore.apis.entity.RDFile;
import com.liftore.apis.entity.RDRating;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface RDRatingRepository extends JpaRepository<RDRating, Long> {

    @Query(value = "SELECT new com.liftore.apis.dto.rating.RDCountAndAvgRatingResponseDto(COUNT(rr.id),  ROUND(AVG(rr.rating),1)) " + "FROM RDRating rr  " + "WHERE rr.product.id = :productId")
    RDCountAndAvgRatingResponseDto findCountByProductId(Long productId);


    @Query(value = "SELECT new com.liftore.apis.dto.rating.RDCountSpecificRatingResponseDto( CASE " + "        WHEN rr.rating>=1 AND rr.rating<2  THEN '1' " + "        WHEN rr.rating>=2 AND rr.rating<3  THEN '2' " + "        WHEN rr.rating>=3 AND rr.rating<4 THEN '3' " + "        WHEN rr.rating>=4 AND rr.rating<5  THEN '4' " + "        WHEN rr.rating = 5 THEN '5' " + "    END AS star , " + "    COUNT(*) ) " + "FROM " + "    RDRating rr " + "WHERE " + "  rr.product.id = :productId " + "GROUP BY  " + "  star " + "ORDER BY  " + "  star")
    List<RDCountSpecificRatingResponseDto> findAllRatingsCount(Long productId);

    @Query(value = "SELECT rr.review.images FROM RDRating rr " + "WHERE rr.product.id = :id")
    Page<RDFile> findAllImagesByProductId(Long id, Pageable pageable);

    @Query(value = "SELECT rr from RDRating rr WHERE rr.product.id = :productId AND rr.user.id = :id")
    RDRating findByUserAndProductId(Long id, Long productId);

    Page<RDRating> findAllByProductIdAndReviewIsNotNull(Long productId, Pageable pageable);
    @Query(value = "select rr from RDRating  rr where rr.product.id = :productId and rr.review.images is not empty")
    Page<RDRating> findAllByProductIdAndReviewImageIsNotNull(Long productId, Pageable pageable);
    @Query(value = """
    SELECT new com.liftore.apis.dto.review.RDImageReviewResponseDto(img, rr)
    FROM RDRating rr
    JOIN rr.review r
    JOIN r.images img
    WHERE rr.product.id = :productId
""",
            countQuery = """
    SELECT COUNT(img)
    FROM RDRating rr
    JOIN rr.review r
    JOIN r.images img
    WHERE rr.product.id = :productId
""")
    Page<RDImageReviewResponseDto> findRatingsWithReviewImagesUsingDTO(Long productId, Pageable pageable);

}
