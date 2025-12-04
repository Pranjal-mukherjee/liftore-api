package com.liftore.apis.serviceimpl;

import com.ibm.icu.text.RuleBasedNumberFormat;
import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dto.invoice.RDCustomerInvoiceShipmentItemRequestDto;
import com.liftore.apis.dto.invoice.RDCustomerInvoiceShipmentRequestDto;
import com.liftore.apis.dto.invoice.RDSellerInvoiceShipmentItemRequestDto;
import com.liftore.apis.dto.invoice.RDSellerInvoiceShipmentRequestDto;
import com.liftore.apis.entity.*;
import com.liftore.apis.enums.RDProductStatus;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.external.apis.service.IRDDeliveryService;
import com.liftore.apis.payment.order.*;
import com.liftore.apis.repository.RDCustomerInvoiceRepository;
import com.liftore.apis.repository.RDSellerRepository;
import com.liftore.apis.service.*;
import org.apache.pdfbox.multipdf.PDFMergerUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.xhtmlrenderer.pdf.ITextRenderer;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static java.nio.file.Files.deleteIfExists;


@Service
public class RDInvoiceService implements IRDInvoiceService {
    private final IRDOrderService orderService;
    private Logger logger = LoggerFactory.getLogger(RDInvoiceService.class);

    private final TemplateEngine templateEngine;
    private final IRDUserService userService;
    private final IRDProductVariantService productVariantService;
    private final RDCustomerInvoiceRepository customerInvoiceRepository;
    private final IRDFileService fileService;
    private final RDOrderShipmentRepository orderShipmentRepository;
    @Value("${file.upload.docs.path}")
    private String BASE_PATH;
    private final RDSellerRepository sellerRepository;
    private final RDOrderShipmentItemRepository orderShipmentItemRepository;

    public RDInvoiceService(IRDOrderService orderService, TemplateEngine templateEngine, IRDUserService userService, IRDProductVariantService productVariantService, RDCustomerInvoiceRepository customerInvoiceRepository, IRDFileService fileService, RDOrderShipmentRepository orderShipmentRepository, RDSellerRepository sellerRepository, RDOrderShipmentItemRepository orderShipmentItemRepository) {
        this.orderService = orderService;
        this.templateEngine = templateEngine;
        this.userService = userService;
        this.productVariantService = productVariantService;
        this.customerInvoiceRepository = customerInvoiceRepository;
        this.fileService = fileService;
        this.orderShipmentRepository = orderShipmentRepository;
        this.sellerRepository = sellerRepository;
        this.orderShipmentItemRepository = orderShipmentItemRepository;
    }

    @Transactional
    @Override
    public BufferedInputStream getShipmentInvoice(String orderId) {
        String userName = CommonUtils.getUserName();
        RDUser user = userService.findByMobileNumber(userName);
        if (user == null) {
            throw new RDBaseException("User not found", HttpStatus.NOT_FOUND.value());
        }
        List<RDCustomerInvoiceShipmentItemRequestDto> customerInvoiceShipment = new ArrayList<>();
        Optional<RDOrder> order = orderService.findByOrderId(orderId);

        if (order.isPresent()) {
            RDOrder orderObj = order.get();
            String invoicePath = BASE_PATH + "invoices/customer-invoice/" + orderId;
            if (orderObj.getOrderStatus() != RDProductStatus.CANCELLED) {
                List<RDOrderShipment> orderShipmentList = orderObj.getOrderShipments();
                for (RDOrderShipment orderShipment : orderShipmentList) {
                    String shippingID = orderShipment.getShipmentId();
                    String shipmentFileName = "shipment-" + shippingID + ".pdf";
                    String shipmentPath = invoicePath + "/" + shipmentFileName;
                    if (!checkPathExists(shipmentPath)) {
                        downloadAndStoreShipmentInvoice(orderShipment, user, orderObj, invoicePath);
                    }
                }
                //return all invoices
                String fileName = "order-" + orderId + "-invoice.pdf";
                try {
                    BufferedInputStream inputStream = fileService.getMergedFiles(invoicePath, fileName);
                    orderObj.setInvoiceURL(invoicePath + fileName);
                    orderService.save(orderObj);
                    return inputStream;
                } catch (Exception e) {
                    throw new RDBaseException("Exception Occurred While Merging the shipments", HttpStatus.PROCESSING.value());
                }

            } else {
                throw new RDBaseException("Invoice can not be generated for cancelled order", HttpStatus.BAD_REQUEST.value());
            }
        }
        return null;
    }

    private void downloadAndStoreShipmentInvoice(RDOrderShipment orderShipment, RDUser user, RDOrder orderObj, String invoicePath) {

        // shipement created
        if (orderShipment.getShipmentStatus() != RDProductStatus.CANCELLED) {
            RDCustomerInvoice customerInvoice = new RDCustomerInvoice();
            RDCustomerInvoiceShipmentRequestDto customerInvoiceShipmentRequest = new RDCustomerInvoiceShipmentRequestDto();
            String shipmentId = getInvoiceData(orderShipment, user, orderObj, customerInvoice, customerInvoiceShipmentRequest);

            //shipement ended

            //now take the url for shipment after it is downloaded
            try {
                ByteArrayResource resource = downloadShipmentInvoice(customerInvoiceShipmentRequest);

                String shipmentPdfURL = storePdf(resource, invoicePath, shipmentId);
                if (shipmentPdfURL == null) {
                    throw new RDBaseException("Exception occurred while storing pdf", HttpStatus.FORBIDDEN.value());
                }
                customerInvoice.setShipmentPDFUrl(shipmentPdfURL);
                customerInvoiceRepository.save(customerInvoice);

            } catch (Exception e) {
                logger.info("Error occurred while converting html to pdf" + e.getMessage());
            }
        } else {
            throw new RDBaseException("Invoice can not be generated for cancelled shipment ", HttpStatus.BAD_REQUEST.value());
        }

    }

    private String getInvoiceData(RDOrderShipment orderShipment, RDUser user, RDOrder orderObj, RDCustomerInvoice customerInvoice, RDCustomerInvoiceShipmentRequestDto customerInvoiceShipmentRequest) {
        //setting  customer invoice entity
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM d, yyyy");
        DateTimeFormatter formatter1 = DateTimeFormatter.ofPattern("yyMMdd");
        customerInvoice.setUser(user);
        String shipmentId = orderShipment.getShipmentId();
        customerInvoice.setShipmentID(shipmentId);
        String invoiceDate = LocalDateTime.now().format(formatter1);
        String invoiceId = "ADMNT - " + invoiceDate + orderShipment.getId();
        customerInvoice.setInvoiceId(invoiceId);
        customerInvoice.setOrder(orderObj);
        Double totalShipmentPrice = orderShipment.getTotalAmount();
        customerInvoice.setTotalShipmentAmount(totalShipmentPrice);

        //....

        //setting customer shipment dto

        //setting seller info
        RDSeller seller = orderShipment.getSeller();
        customerInvoiceShipmentRequest.setInvoiceId(invoiceId);
        customerInvoiceShipmentRequest.setIssuedOn(LocalDateTime.now().format(formatter));
        customerInvoiceShipmentRequest.setSellerName(seller.getFullName());
        customerInvoiceShipmentRequest.setSellerMobile(seller.getMobileNumber());
        customerInvoiceShipmentRequest.setSellerCity(seller.getCity());
        customerInvoiceShipmentRequest.setSellerAddress(seller.getAddress());
        customerInvoiceShipmentRequest.setSellerCountry(seller.getCountry());
        customerInvoiceShipmentRequest.setSellerPostalCode(seller.getPostalCode());
        customerInvoiceShipmentRequest.setSellerState(seller.getState());
        customerInvoiceShipmentRequest.setPanNo(seller.getPanNumber());
        customerInvoiceShipmentRequest.setGstIn(seller.getGstIN());
        customerInvoiceShipmentRequest.setFssai(seller.getFoodSafetyNumber());

        //end

        //setting biller info

        String taxType = null;


        if (seller.getState().equals(orderObj.getShipmentState())) {
            taxType = "CGST+SGST";
        } else {
            taxType = "IGST";
        }
        customerInvoiceShipmentRequest.setTaxType(taxType);
        customerInvoiceShipmentRequest.setShipmentCity(orderObj.getShipmentCity());
        customerInvoiceShipmentRequest.setShipmentCountry("India");
        customerInvoiceShipmentRequest.setShipmentState(orderObj.getShipmentState());
        customerInvoiceShipmentRequest.setShipmentAddress(orderObj.getShipmentAddress());
        customerInvoiceShipmentRequest.setShipmentPincode(orderObj.getShipmentPincode());
        customerInvoiceShipmentRequest.setShipmentMobile(orderObj.getShipmentMobileNumber());
        String[] fullShippingName = orderObj.getShipTo().split(" ");
        customerInvoiceShipmentRequest.setShipmentName(fullShippingName[0] + " " + fullShippingName[fullShippingName.length - 1]);
        customerInvoiceShipmentRequest.setBillerAddress(orderObj.getBillingAddress());
        customerInvoiceShipmentRequest.setBillerCity(orderObj.getBillingCity());
        customerInvoiceShipmentRequest.setBillerCountry("India");
        String[] fullBillingName = orderObj.getBillTo().split(" ");
        customerInvoiceShipmentRequest.setBillerName(fullBillingName[0] + " " + fullShippingName[fullShippingName.length - 1]);
        customerInvoiceShipmentRequest.setBillerPincode(orderObj.getBillingPincode());
        customerInvoiceShipmentRequest.setBillerMobile(orderObj.getBillingMobileNumber());
        customerInvoiceShipmentRequest.setBillerState(orderObj.getBillingState());


        //end


        customerInvoiceShipmentRequest.setTotalShipmentPrice(totalShipmentPrice);

        // ....
        List<RDOrderShipmentItem> orderShipmentItems = orderShipment.getOrderShipmentItems();
        List<RDCustomerInvoiceShipmentItemRequestDto> customerInvoiceShipmentItemRequestList = new ArrayList<>();
        int i = 1;
        for (RDOrderShipmentItem orderShipmentItem : orderShipmentItems) {

            if (orderShipmentItem.getShipmentItemStatus() != RDProductStatus.CANCELLED) {
                RDCustomerInvoiceShipmentItemRequestDto customerInvoiceShipmentItemRequestDto = new RDCustomerInvoiceShipmentItemRequestDto();
                customerInvoiceShipmentItemRequestDto.setsNo(i);
                int quantity = orderShipmentItem.getQuantity();
                customerInvoiceShipmentItemRequestDto.setQuantity(quantity);
                Long variantId = orderShipmentItem.getVariantId();
                Optional<RDProductVariant> productVariant = productVariantService.findById(variantId);
                if (productVariant.isPresent()) {
                    RDProductVariant productVariantObj = productVariant.get();
                    List<RDProductSeller> listProductSeller = productVariantObj.getSellers();
                    RDProductSeller productSellerObj = listProductSeller.stream().filter(productSeller -> productSeller.getSellerId() == seller.getId()).findFirst().orElse(null);
                    if (productSellerObj != null) {
                        customerInvoiceShipmentItemRequestDto.setSkuCode("SKU-" + productSellerObj.getSku());
                    }
                    Double gst = productVariantObj.getProduct().getGst();
                    String gstPercentage = gst + "%";
                    if ("CGST+SGST".equals(taxType)) {
                        Double halfGST = gst / 2;
                        gstPercentage = halfGST + "% + " + halfGST + "%";
                    }

                    customerInvoiceShipmentItemRequestDto.setTaxRate(gstPercentage);
                    Integer totalGST = gst.intValue() + 100;
                    Double productUnitPrice = (orderShipmentItem.getPrice() / totalGST) * 100;
                    Double roundUnitPrice = CommonUtils.roundDecimalsToTwoPlaces(productUnitPrice);
                    Double productTotalPrice = orderShipmentItem.getTotalPrice();

                    Double netAmount = productUnitPrice * quantity;
                    Double roundNetAmount = CommonUtils.roundDecimalsToTwoPlaces(netAmount);
                    customerInvoiceShipmentItemRequestDto.setNetAmount(roundNetAmount);

                    customerInvoiceShipmentItemRequestDto.setUnitPrice(roundUnitPrice);
                    customerInvoiceShipmentItemRequestDto.setTitle(productVariantObj.getTitle());
                    Double gstAmount = productTotalPrice - netAmount;
                    customerInvoiceShipmentItemRequestDto.setTaxAmount(CommonUtils.roundDecimalsToTwoPlaces(gstAmount));
                    customerInvoiceShipmentItemRequestDto.setTotalAmount(productTotalPrice);

                }
                customerInvoiceShipmentItemRequestList.add(customerInvoiceShipmentItemRequestDto);
            } else {
                throw new RDBaseException("Invoice can not be generated for cancelled Product", HttpStatus.BAD_REQUEST.value());
            }
            i++;
        }
        customerInvoiceShipmentRequest.setItems(customerInvoiceShipmentItemRequestList);
        customerInvoiceShipmentRequest.setDeliveryCharge(CommonUtils.roundDecimals(orderShipment.getTotalShippingCost()));
        customerInvoiceShipmentRequest.setCodCharge(CommonUtils.roundDecimals(orderShipment.getCodChargePerShipment()));
        Double invoiceTotal = orderShipment.getTotalAmount() + orderShipment.getTotalShippingCost() + orderShipment.getCodChargePerShipment();
        invoiceTotal = CommonUtils.roundDecimals(invoiceTotal);
        customerInvoiceShipmentRequest.setInvoiceTotal(invoiceTotal);
        RuleBasedNumberFormat numberToWordFormatter = new RuleBasedNumberFormat(Locale.US, RuleBasedNumberFormat.SPELLOUT);
        String result = numberToWordFormatter.format(invoiceTotal).toUpperCase();
        customerInvoiceShipmentRequest.setAmountInWords(result.replace("-", " "));
        return shipmentId;
    }


    private boolean checkPathExists(String path) {
        Path existingPath = Paths.get(path);
        return Files.exists(existingPath);
    }

    @Override
    public BufferedInputStream getShipLabelInvoice(String shippingId, String orderId) {
        String invoicePath = BASE_PATH + "invoices/customer-invoice/" + orderId;

        String labelFileName = "label-" + shippingId + ".pdf";

        String labelInvoicePath = invoicePath + "/" + labelFileName;
        String shipmentFileName = "shipment-" + shippingId + ".pdf";
        String shipmentInvoicePath = invoicePath + "/" + shipmentFileName;
        PDFMergerUtility pdfMergerUtility = new PDFMergerUtility();

        // Convert to Path objects
        Path shipmentPath = Paths.get(shipmentInvoicePath);
        Path labelPath = Paths.get(labelInvoicePath);
        RDOrderShipment orderShipment = orderShipmentRepository.findByShipmentId(shippingId);
        RDOrder order = orderShipment.getOrder();
        IRDDeliveryService deliveryService1 = orderService.getDeliveryService(orderShipment);
        // Check if both files exist
        try {
            deleteIfExists(labelPath);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        deliveryService1.downloadLabelPDF(orderShipment.getDeliveryServiceShipmentId(), shippingId, invoicePath,orderShipment.getWbn());

        if (!checkPathExists(shipmentInvoicePath)) {
            downloadAndStoreShipmentInvoice(orderShipment, order.getUser(), order, invoicePath);
        }


        // Prepare merged file path
        String mergedFileName = "ship-label-" + shippingId + "-invoice.pdf";
        ;
        String mergedFilePath = invoicePath + "/" + mergedFileName;
        Path mergedPath = Paths.get(mergedFilePath);

        try {
            deleteIfExists(mergedPath);
            if (labelPath.toFile().exists()) {
                pdfMergerUtility.addSource(labelPath.toFile());
            }

            pdfMergerUtility.addSource(shipmentPath.toFile());

            // Set destination for the merged PDF
            pdfMergerUtility.setDestinationFileName(mergedFilePath);

            // Perform the merge
            pdfMergerUtility.mergeDocuments(null);

            // Return the merged PDF as a BufferedInputStream
            return new BufferedInputStream(Files.newInputStream(mergedPath));
        } catch (Exception e) {
            e.printStackTrace();
            logger.error("Error merging PDFs for shippingId: " + shippingId, e);
            throw new RuntimeException("Error merging PDFs", e);
        }
    }

    @Override
    public BufferedInputStream getSellerInvoice(Long sellerId, Instant fromDate, Instant toDate) {
        String invoicePath = BASE_PATH + "invoices/seller-invoice/" + sellerId;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
        Context context = new Context();
        RDSellerInvoiceShipmentRequestDto sellerInvoiceShipmentRequestDto = sellerData(sellerId, fromDate, toDate);
        context.setVariable("seller", sellerInvoiceShipmentRequestDto); // Uncomment and set the variables as needed
        String htmlContent = templateEngine.process("invoices/seller-invoice", context);
        try {
            ByteArrayOutputStream pdfOutputStream = new ByteArrayOutputStream();
            ITextRenderer renderer = new ITextRenderer();
            renderer.setDocumentFromString(htmlContent, "file:///");
            renderer.layout();
            renderer.createPDF(pdfOutputStream);
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(pdfOutputStream.toByteArray());
            //store the pdf in spefic location
            File directory = new File(invoicePath);
            if (!directory.exists()) {
                boolean created = directory.mkdirs();
                if (!created) {
                    throw new RDBaseException("Failed to create invoice directory: " + invoicePath, HttpStatus.NOT_IMPLEMENTED.value());
                }
            }
            // Generate unique file name for the PDF
            String fileName = "seller - " + LocalDateTime.now().format(formatter) + "-invoice.pdf";
            try {
                File pdfFile = new File(directory, fileName);
                FileOutputStream fos = new FileOutputStream(pdfFile);
                fos.write(pdfOutputStream.toByteArray());
            } catch (Exception e) {
                return null;
            }

            return new BufferedInputStream(byteArrayInputStream);
        } catch (Exception e) {
            throw new RDBaseException("Error generating PDF: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    private RDSellerInvoiceShipmentRequestDto sellerData(Long sellerId, Instant fromDate, Instant toDate) {
        RDSellerInvoiceShipmentRequestDto sellerInvoiceShipmentRequestDto = new RDSellerInvoiceShipmentRequestDto();
        Optional<RDSeller> seller = sellerRepository.findById(sellerId);
        if (seller.isPresent()) {
            RDSeller sellerObj = seller.get();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
            sellerInvoiceShipmentRequestDto.setSellerAddress(sellerObj.getAddress());
            sellerInvoiceShipmentRequestDto.setSellerCity(sellerObj.getCity());
            sellerInvoiceShipmentRequestDto.setSellerCountry("India");
            sellerInvoiceShipmentRequestDto.setSellerMobile(sellerObj.getMobileNumber());
            sellerInvoiceShipmentRequestDto.setSellerName(sellerObj.getFullName());
            sellerInvoiceShipmentRequestDto.setSellerPostalCode(sellerObj.getPostalCode());
            sellerInvoiceShipmentRequestDto.setSellerState(sellerObj.getState());
            sellerInvoiceShipmentRequestDto.setGstIn(sellerObj.getGstIN());
            Instant estDate = Instant.now().plus(2, ChronoUnit.DAYS);
            sellerInvoiceShipmentRequestDto.setEstimatedDate(CommonUtils.getStringFromInstant(estDate, formatter));
            List<RDOrderShipmentItem> itemList = orderShipmentItemRepository.findBySeller(sellerId);
            int sNo = 1;
            Double total = 0.0;
            List<RDSellerInvoiceShipmentItemRequestDto> sellerInvoiceShipmentItemRequestDtoList = new ArrayList<>();
            for (RDOrderShipmentItem item : itemList) {
                if (item.getDeliveryDate() != null && item.getDeliveryDate().isAfter(fromDate) &&
                        item.getDeliveryDate().isBefore(toDate) && item.isItemCompleted()) {
                    RDSellerInvoiceShipmentItemRequestDto sellerInvoiceShipmentItemRequestDto = new RDSellerInvoiceShipmentItemRequestDto();
                    sellerInvoiceShipmentItemRequestDto.setsNo(sNo++);
                    Optional<RDProductVariant> productVariant = productVariantService.findById(item.getVariantId());
                    if (productVariant.isPresent()) {
                        RDProductVariant productVariantObj = productVariant.get();
                        sellerInvoiceShipmentItemRequestDto.setName(productVariantObj.getTitle());
                        sellerInvoiceShipmentItemRequestDto.setQty(item.getQuantity());
                        Double amount = item.getFinalPrice() - item.getSellerPrice();
                        Double gstPercent = item.getGstPercentage() + 100;
                        Double rate = (amount / gstPercent) * 100;
                        sellerInvoiceShipmentItemRequestDto.setGstAmount(amount - rate);
                        sellerInvoiceShipmentItemRequestDto.setRate(rate);
                        sellerInvoiceShipmentItemRequestDto.setTotal(amount);
                        total += amount;
                    } else {
                        throw new RDBaseException("Product not Present", HttpStatus.NOT_FOUND.value());
                    }
                    sellerInvoiceShipmentItemRequestDtoList.add(sellerInvoiceShipmentItemRequestDto);
                }
            }
            sellerInvoiceShipmentRequestDto.setItems(sellerInvoiceShipmentItemRequestDtoList);
            sellerInvoiceShipmentRequestDto.setFinalPrice(total);
            RuleBasedNumberFormat numberToWordFormatter = new RuleBasedNumberFormat(Locale.US, RuleBasedNumberFormat.SPELLOUT);
            String result = numberToWordFormatter.format(total).toUpperCase();
            sellerInvoiceShipmentRequestDto.setAmountInWords(result.replace("-", " "));
            return sellerInvoiceShipmentRequestDto;

        }
        throw new RDBaseException("Seller Not Found", HttpStatus.NOT_FOUND.value());
    }


    private String storePdf(ByteArrayResource resource, String invoicePath, String shipmentId) {
        File directory = new File(invoicePath);
        //make the directory if does not exists
        if (!directory.exists()) {
            boolean created = directory.mkdirs();
            if (!created) {
                throw new RDBaseException("Failed to create invoice directory: " + invoicePath, HttpStatus.NOT_IMPLEMENTED.value());
            }
        }
        // Generate unique file name for the PDF
        String fileName = "shipment-" + shipmentId + ".pdf";

        // Write the PDF data to the file
        try {
            File pdfFile = new File(directory, fileName);
            FileOutputStream fos = new FileOutputStream(pdfFile);
            fos.write(resource.getByteArray());
            return pdfFile.getAbsolutePath();

        }

        // Return the path to the stored file
        catch (Exception e) {
            return null;
        }
    }


    public ByteArrayResource downloadShipmentInvoice(RDCustomerInvoiceShipmentRequestDto customerInvoiceShipmentRequestDto) {
        Context context = new Context();
        context.setVariable("shipment", customerInvoiceShipmentRequestDto);
        String htmlContent = templateEngine.process("invoices/customer-invoice", context);
        try {
            ByteArrayOutputStream pdfOutputStream = new ByteArrayOutputStream();
            ITextRenderer renderer = new ITextRenderer();
            renderer.setDocumentFromString(htmlContent, "file:///");
            renderer.layout();
            renderer.createPDF(pdfOutputStream);
            ByteArrayResource arrayResource = new ByteArrayResource(pdfOutputStream.toByteArray());
            logger.info("Invoice payload : {}", arrayResource);
            return arrayResource;
        } catch (Exception e) {
            throw new RDBaseException("Error generating PDF: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }
}
