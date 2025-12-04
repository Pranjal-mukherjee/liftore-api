package com.liftore.apis.serviceimpl;

import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dto.invoice.RDExcelSheetRequestDto;
import com.liftore.apis.entity.RDBrand;
import com.liftore.apis.entity.RDProductSeller;
import com.liftore.apis.entity.RDProductVariant;
import com.liftore.apis.entity.RDSeller;
import com.liftore.apis.enums.RDSellerPaymentStatus;
import com.liftore.apis.enums.RDSellerType;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.payment.order.RDOrder;
import com.liftore.apis.payment.order.RDOrderShipment;
import com.liftore.apis.payment.order.RDOrderShipmentItem;
import com.liftore.apis.payment.order.RDOrderShipmentItemRepository;
import com.liftore.apis.service.IRDDownloadExcelService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class RDDownloadExcelService implements IRDDownloadExcelService {
    private final RDOrderShipmentItemRepository orderShipmentItemRepository;
    private final RDProductVariantService productVariantService;

    public RDDownloadExcelService(RDOrderShipmentItemRepository orderShipmentItemRepository, RDProductVariantService productVariantService) {
        this.orderShipmentItemRepository = orderShipmentItemRepository;
        this.productVariantService = productVariantService;
    }

    @Override
    public byte[] getExcel(RDExcelSheetRequestDto excelSheetRequestDto) {

        List<RDOrderShipmentItem> items = new ArrayList<>();
        List<Long> sellerIds = excelSheetRequestDto.getSellerIds();
        Instant fromDate = excelSheetRequestDto.getFromDate();
        Instant toDate = excelSheetRequestDto.getToDate();
        RDSellerPaymentStatus paymentStatus;
        if (excelSheetRequestDto.getSellerPaymentStatus() != null) {
            paymentStatus = excelSheetRequestDto.getSellerPaymentStatus();
        } else {
            paymentStatus = RDSellerPaymentStatus.UNPAID;
        }


        if (sellerIds != null && !sellerIds.isEmpty()) {
            for (Long sellerId : sellerIds) {
                List<RDOrderShipmentItem> itemList = orderShipmentItemRepository.findBySeller(sellerId);
                if (itemList != null && !itemList.isEmpty()) {
                    items.addAll(itemList);
                }

            }

        } else {
            items = orderShipmentItemRepository.findAll();
        }
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Orders");
            AtomicInteger rowCount = new AtomicInteger();

            // Create Header Row
            Row headerRow = sheet.createRow(rowCount.getAndIncrement());
            String[] headers = {
                    "S.no", "Seller Name", "Shop Name","Seller Type", "Brand Name", "Order ID", "Shipment ID", "Date Of Order"
                    , "SKU Code", "Product Name", "Product Quantity", "Unit Price", "Net Amount"
                    , "GST%", "GST Amount", "Total Amount", "Logistic Bearable Amount",
                    "Customer Delivery Charge", "Final Price", "Seller Price","Seller Price Post Deduction", "Final Price Payable to Seller","Shopperce Documented",
                    "Razorpay Amount", "Shopperce Actual", "Logistics Amount", "Shop Profit", "Shopperce Profit",
                    "Delivery Date", "Return Cost","COD Charge"
            };
            Map<String,String> legends = new HashMap<>();
            legends.put("Product Quantity", "No of products Ordered");
            legends.put("Unit Price","Price for 1 Product Exclusive of GST");
            legends.put("Net Amount","Product QTY * Unit Price");
            legends.put("Total Amount","Net Amount + GST Amount");
            legends.put("Logistic Bearable Amount","The cost of logistics bear by Shopperce/Seller");
            legends.put("Customer Delivery Charge","The remaining amount of logistics beared by customer");
            legends.put("Final Price","Total Amount + Customer Delivery Charge");
            legends.put("Final Price Payable to Seller","Seller will get this much amount");
            legends.put("Shop Profit","The Shop will get this much amount");


            int colCount = 0;
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(colCount++);
                cell.setCellValue(headers[i]);
                CellStyle style = workbook.createCellStyle();
                Font font = workbook.createFont();
                font.setBold(true);
                if(i == 21) {
                    font.setColor(IndexedColors.GREEN.getIndex());
                }
                style.setFont(font);
                cell.setCellStyle(style);
            }
            items.forEach(item -> {
                if (item.getReturnExpiringDate() != null) {
                    if (item.getReturnExpiringDate().isAfter(fromDate) && item.getReturnExpiringDate().isBefore(toDate)) {
                        item.setItemCompleted(true);
                    }
                }
            });
            items.stream().filter(item -> item.getDeliveryDate() != null && item.getDeliveryDate().isAfter(fromDate) &&
                    item.getDeliveryDate().isBefore(toDate) && item.isItemCompleted() && paymentStatus.equals(item.isAmountPaidToSeller())).forEach(item -> {
                Row row = sheet.createRow(rowCount.getAndIncrement());
                createExcelFromData(item, row);
            });
            rowCount.getAndIncrement();
            rowCount.getAndIncrement();
            rowCount.getAndIncrement();
            legends.forEach((key, value) -> {
                Row row = sheet.createRow(rowCount.getAndIncrement());
                Cell cell0 = row.createCell(8);
                cell0.setCellValue(key);
                CellStyle style = workbook.createCellStyle();
                Font font = workbook.createFont();
                font.setBold(true);
                style.setFont(font);
                cell0.setCellStyle(style);

                Cell cell1 = row.createCell(9);
                cell1.setCellValue(value);

            });
            // Adjust Column Width
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Write to ByteArrayOutputStream
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            workbook.close();

            return outputStream.toByteArray();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return new byte[0];
    }

    private void createExcelFromData(RDOrderShipmentItem item, Row row) {
        if (RDSellerPaymentStatus.UNPAID.equals(item.isAmountPaidToSeller())) {
            item.setAmountPaidToSeller(RDSellerPaymentStatus.PAID);
            orderShipmentItemRepository.save(item);
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
        row.createCell(0).setCellValue(row.getRowNum());

        RDSeller seller = item.getOrderShipment().getSeller();
        row.createCell(1).setCellValue(seller.getFullName());
        row.createCell(2).setCellValue(item.getPartner());
        row.createCell(3).setCellValue(seller.getSellerType().name());
        RDOrder order = item.getOrderShipment().getOrder();
        row.createCell(5).setCellValue(order.getOrderId());
        row.createCell(6).setCellValue(item.getOrderShipment().getShipmentId());
        row.createCell(7).setCellValue(CommonUtils.getStringFromInstant(order.getCreatedAt(), formatter));
        Optional<RDProductVariant> productVariant = productVariantService.findById(item.getVariantId());
        if (productVariant.isPresent()) {
            RDProductVariant productVariantObj = productVariant.get();
            List<RDProductSeller> listProductSeller = productVariantObj.getSellers();
            RDProductSeller productSellerObj = listProductSeller.stream().filter(productSeller -> productSeller.getSellerId() == seller.getId()).findFirst().orElse(null);
            if (productSellerObj != null) {
                row.createCell(8).setCellValue(productSellerObj.getSku());
            }
            RDBrand brand = productVariantObj.getProduct().getBrand().getFirst();
            if (brand != null) {
                row.createCell(4).setCellValue(brand.getName());
            }
            row.createCell(9).setCellValue(productVariantObj.getTitle());
            row.createCell(10).setCellValue(item.getQuantity());
            row.createCell(11).setCellValue(item.getUnitPrice());
            row.createCell(12).setCellValue(item.getNetAmount());
            row.createCell(13).setCellValue(item.getGstPercentage());
            row.createCell(14).setCellValue(item.getGstAmount());
            row.createCell(15).setCellValue(item.getTotalPrice());
            row.createCell(16).setCellValue(item.getBearableAmount());
            row.createCell(17).setCellValue(item.getShippingCost());
            row.createCell(18).setCellValue(item.getFinalPrice());
            row.createCell(19).setCellValue(item.getSellerPrice());
            if(RDSellerType.COMMISSION_10.equals(seller.getSellerType())){
                row.createCell(20).setCellValue(item.getBearableAmount()+item.getRazorpayCost());
            }
            else{
                row.createCell(20).setCellValue(0);
            }
            row.createCell(21).setCellValue(row.getCell(19).getNumericCellValue() - row.getCell(20).getNumericCellValue());
            row.createCell(22).setCellValue(item.getShopperceDocumented());
            row.createCell(23).setCellValue(item.getRazorpayCost());
            row.createCell(24).setCellValue(item.getShopperceActualAmount());
            row.createCell(25).setCellValue(item.getShopperceLogistics());
            row.createCell(26).setCellValue(item.getShopProfit());
            row.createCell(27).setCellValue(item.getShopperceProfit());
            row.createCell(28).setCellValue(CommonUtils.getStringFromInstant(item.getDeliveryDate(), formatter));
            row.createCell(29).setCellValue(item.getOrderShipment().getReturnShippingCost());
            row.createCell(30).setCellValue(item.getCodChargePerItem());

        } else {
            throw new RDBaseException("Product Not Found", HttpStatus.NOT_FOUND.value());
        }
    }
}
