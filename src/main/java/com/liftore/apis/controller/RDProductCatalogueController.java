package com.liftore.apis.controller;

import com.liftore.apis.dto.product.RDMenuBuilderProductDto;
import com.liftore.apis.dto.product.RDProductBasicInfoDto;
import com.liftore.apis.service.IRDPartnerProductService;
import com.liftore.apis.service.IRDSearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Product Catalogue")
@SecurityRequirement(name = "Partner")
@RestController
@RequestMapping("api/v1/public/partners/products/catalogues")
public class RDProductCatalogueController {

    private final IRDPartnerProductService partnerProductService;
    private final IRDSearchService searchService;
    public RDProductCatalogueController(IRDPartnerProductService partnerProductService, IRDSearchService searchService) {
        this.partnerProductService = partnerProductService;
        this.searchService = searchService;
    }

    @Operation(
            summary = "Find all products by category",
            description = "Fetch a paginated list of products for a specific category, with optional filters.",
            parameters = {
                    @Parameter(name = "url", description = "URL of menu builder", required = true, example = "/category/urlname"),
                    @Parameter(name = "isFilter", description = "Required filter value in boolean", required = false, example = "true/false"),
                    @Parameter(name = "color", description = "Filter products by color id", required = false, example = "1,2,3"),
                    @Parameter(name = "size", description = "Filter products by size id", required = false, example = "1,2"),
                    @Parameter(name = "price", description = "Price range filter (min_max)", required = false, example = "100_500"),
                    @Parameter(name = "sortBy", description = "Sorting criteria (recommended, new-arrivals, low-to-high, high-to-low)", example = "recommended"),
                    @Parameter(name = "pageNo", description = "Page number (0-indexed)", schema = @Schema(defaultValue = "0")),
                    @Parameter(name = "pageSize", description = "Number of items per page", schema = @Schema(defaultValue = "25"))
            },
            responses = {
                    @ApiResponse(responseCode = "404", description = "Partner not found",
                            content = @Content(schema = @Schema(
                                    example = "{\"statusCode\": 404, \"message\": \"Header partner not found\", \"timestamp\": 1729098900099}"))),
                    @ApiResponse(responseCode = "500", description = "Internal server error",
                            content = @Content(schema = @Schema(
                                    example = "{\"statusCode\": 500, \"message\": \"Internal Server Error\", \"timestamp\": 1729098900099}"))),
            }
    )
    @GetMapping("/category/url")
    public ResponseEntity<RDMenuBuilderProductDto> findAllByCategory(HttpServletRequest httpServletRequest) {
        return ResponseEntity.ok(partnerProductService.findAllByCategory(httpServletRequest));
    }

    @Operation(
            summary = "Find all products by search keyword",
            description = "Fetch a paginated list of products for a specific category, with optional filters.",
            parameters = {
                    @Parameter(name = "searchString", description = "URL of menu builder", required = true, example = ""),
                    @Parameter(name = "color", description = "Filter products by color id", required = false, example = "1,2,3"),
                    @Parameter(name = "size", description = "Filter products by size id", required = false, example = "1,2"),
                    @Parameter(name = "price", description = "Price range filter (min_max)", required = false, example = "100_500"),
                    @Parameter(name = "sortBy", description = "Sorting criteria (recommended, new-arrivals, low-to-high, high-to-low)", example = "recommended"),
                    @Parameter(name = "pageNo", description = "Page number (0-indexed)", schema = @Schema(defaultValue = "0")),
                    @Parameter(name = "pageSize", description = "Number of items per page", schema = @Schema(defaultValue = "25"))
            },
            responses = {
                    @ApiResponse(responseCode = "404", description = "Partner not found",
                            content = @Content(schema = @Schema(
                                    example = "{\"statusCode\": 404, \"message\": \"Header partner not found\", \"timestamp\": 1729098900099}"))),
                    @ApiResponse(responseCode = "500", description = "Internal server error",
                            content = @Content(schema = @Schema(
                                    example = "{\"statusCode\": 500, \"message\": \"Internal Server Error\", \"timestamp\": 1729098900099}"))),
            }
    )
//    @GetMapping("/search")
//    public ResponseEntity<Page<RDProductBasicInfoDto>> findAllBySearch(HttpServletRequest httpServletRequest) {
//        return ResponseEntity.ok(partnerProductService.findAllBySearch(httpServletRequest));
//    }
    @GetMapping("/search")
    public ResponseEntity<Page<RDProductBasicInfoDto>> findByElasticsearch(HttpServletRequest request) {
        Page<RDProductBasicInfoDto> productList = searchService.searchProducts(request);
        return ResponseEntity.ok(productList);
    }
//    @GetMapping("/elastic-data")
//    public ResponseEntity<List<RDFilterAttributePropertyDto>> findFilters(@RequestParam String searchString){
//        return ResponseEntity.ok(searchService.searchFilters(searchString));
//    }
}
