package com.liftore.apis.common;

import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber;
import com.liftore.apis.authentication.dto.RDAuthenticationResponse;
import com.liftore.apis.base.RDBaseEntity;
import com.liftore.apis.entity.RDUser;
import com.liftore.apis.enums.RDClause;
import com.liftore.apis.enums.RDProductStatus;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.jwt.RDJwtService;
import com.liftore.apis.dashboard.publisheruser.entity.RDPartnerUser;
import com.liftore.apis.dashboard.sellerUser.entity.RDSellerUser;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.security.SecureRandom;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class CommonUtils {
    private static Logger logger = LoggerFactory.getLogger(CommonUtils.class);
    private static final String SIGNATURE_KEY = "caXrmHkAn1lYK5BixTKlAl6fyibd";
    public static final List<String> VIDEO_EXTENSIONS = Arrays.asList(
            "mp4", "mkv", "avi", "mov", "wmv", "flv", "webm", "m4v", "3gp", "ogv",
            "ts", "mpeg", "mpg", "rm", "rmvb", "asf", "vob", "mxf", "divx", "f4v"
    );

    // List of common image file extensions
    public static final List<String> IMAGE_EXTENSIONS = Arrays.asList(
            "jpg", "jpeg", "png", "gif", "bmp", "tiff", "tif", "webp", "heif", "ico", "svg", "raw","avif","svg+xml"
    );
    public static final List<String> TEXT_EXTENSIONS = Arrays.asList("txt","doc","docx","ppt","pptx","pdf","css");
    public static final List<String>  ZIP_EXTENSIONS = Arrays.asList("zip","zipx","zip","rar","gz","xlsx","x-tika-ooxml");
    //process orders
    public static final List<String> processOrders = Arrays.asList(
            RDProductStatus.OUT_FOR_DELIVERY.name(),
            RDProductStatus.OUT_FOR_PICKUP.name(),
            RDProductStatus.PICKED_UP.name(),
            RDProductStatus.PICKUP_SCHEDULED.name(),
            RDProductStatus.DISPATCHED.name(),
            RDProductStatus.PRODUCT_CONFIRMED.name()
    );

    //cancel orders
    public static final List<String> cancelledOrders = Arrays.asList(
            RDProductStatus.CANCELLED.name(),
            RDProductStatus.PRODUCT_REJECTED.name()
    );

    //deliver orders
    public static final List<String> deliveredOrders = List.of(
            RDProductStatus.DELIVERED.name()
    );
    //process orders
    public static final List<RDProductStatus> allOrdersStatus = Arrays.asList(
            RDProductStatus.OUT_FOR_DELIVERY,
            RDProductStatus.OUT_FOR_PICKUP,
            RDProductStatus.PICKED_UP,
            RDProductStatus.PICKUP_SCHEDULED,
            RDProductStatus.DISPATCHED,
            RDProductStatus.CANCELLED,
            RDProductStatus.PRODUCT_REJECTED,
            RDProductStatus.DELIVERED,
            RDProductStatus.PRODUCT_CONFIRMED
    );

    public static boolean isValidString(String value) {
        return value != null && !"".equals(value.trim()) && !value.equals("null") && !value.equals("undefined");
    }

    public static boolean isValidInteger(Integer value) {
        return value != null && value != 0;
    }

    public static Pageable getPageable(Integer pageNo, Integer size) {
        return getPageable(pageNo, size, null, null, null);
    }

    public static Pageable getPageable(Integer pageNo, Integer size, String sortBy) {
        return getPageable(pageNo, size, null, sortBy, null);
    }

    public static Pageable getPageable(Integer pageNo, Integer size, Integer defaultSize, String sortBy, String sortDirection) {
        if (pageNo == null) {
            pageNo = 0;
        } else {
            pageNo = Math.max(pageNo - 1, 0);  // Ensure pageNo is non-negative
        }

        if (size == null) {
            size = defaultSize != null ? defaultSize : 25;
        }

        Sort.Order order;
        order = getSortingOrder(sortBy);

        // Log the paging and sorting details
        logger.info("Pageable created with pageNo: {}, size: {}, sortBy: {}, sortDirection: {}",
                pageNo, size, sortBy, sortDirection);

        if (sortBy != null) {
            return PageRequest.of(pageNo, size, Sort.by(order));
        }

        return PageRequest.of(pageNo, size);
    }

    public static Sort.Order getSortingOrder(String sortBy) {
        return getSortingOrder(sortBy, null);
    }

    public static Sort.Order getSortingOrder(String sortBy, String sortDirection) {
        Sort.Order order;
        // Default to descending if no valid direction is provided
        boolean isAscending = "asc".equalsIgnoreCase(sortDirection);
        // Determine the sorting field and direction
        switch (sortBy != null ? sortBy.toLowerCase() : "") {
            case "new-arrivals":
                order = new Sort.Order(isAscending ? Sort.Direction.ASC : Sort.Direction.DESC, "createdAt");
                break;
            case "low-to-high":
                order = new Sort.Order(Sort.Direction.ASC, "price");  // Low to high is always ascending
                break;
            case "high-to-low":
                order = new Sort.Order(Sort.Direction.DESC, "price");  // High to low is always descending
                break;
            default:
                order = new Sort.Order(Sort.Direction.DESC, "id");  // Default: Descending by ID
                break;
        }
        return order;
    }

    public static void printRequestHeaders(HttpServletRequest request) {
        // Get the enumeration of header names
        Enumeration<String> headerNames = request.getHeaderNames();

        // Loop through the headers
        while (headerNames.hasMoreElements()) {
            // Get the header name
            String headerName = headerNames.nextElement();

            // Get the header value(s)
            Enumeration<String> headerValues = request.getHeaders(headerName);

            // Print or process header name and values
            logger.debug("Header Name: " + headerName);

            while (headerValues.hasMoreElements()) {
                String headerValue = headerValues.nextElement();
                logger.debug("Header Value: " + headerValue);
            }
        }
    }

    public static boolean isValidLong(Long value) {
        return value != null && value != 0;
    }

    public static String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf('.') + 1);
    }

    public static String getUserName() {
        UserDetails obj = getUserPrincipal();
        return obj.getUsername();
    }

    public static UserDetails getUserPrincipal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {

            Object principal = authentication.getPrincipal();
            if (principal instanceof RDUser user) {
                return user;
            } else if (principal instanceof RDSellerUser sellerUser) {
                return sellerUser;
            } else if (principal instanceof RDPartnerUser partnerUser) {
                return partnerUser;
            } else if (principal instanceof UserDetails userDetails) {
                return userDetails;
            }
        }
        throw new RDBaseException("Unauthorized", HttpStatus.UNAUTHORIZED.value());
    }


    public static boolean isValidPhoneNumber(String phoneNumber) {
        if (!CommonUtils.isValidString(phoneNumber)) return false;
        return isValidPhoneNumber(phoneNumber, "IN");
    }

    public static boolean isValidPhoneNumber(String phoneNumber, String defaultRegion) {
        if (!CommonUtils.isValidString(defaultRegion)) {
            defaultRegion = "IN";
        }
        PhoneNumberUtil phoneNumberUtil = PhoneNumberUtil.getInstance();
        try {
            Phonenumber.PhoneNumber numberProto = phoneNumberUtil.parse(phoneNumber, defaultRegion);
            return phoneNumberUtil.isValidNumber(numberProto);
        } catch (NumberParseException e) {
            logger.error("NumberParseException was thrown: " + e);
            return false;
        }
    }

    public static <E extends RDBaseEntity> List<E> saveUpdateList(List<E> entityList, E entity) {
        if (entityList == null) {
            entityList = new ArrayList<>();
            entityList.add(entity);
        } else {
            boolean isExist = entityList.stream().anyMatch(ent -> ent.getId().equals(entity.getId()));
            if (!isExist) {
                List<E> newList = new ArrayList<>();
                newList.add(entity);
                entityList = newList;
            }
        }
        return entityList;
    }

    public static String getPartner() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        assert attributes != null;
        HttpServletRequest request = attributes.getRequest();
        return request.getHeader("partner");
    }


    // Method to check if the extension is for a video file
    public static boolean isVideo(String extension) {
        return VIDEO_EXTENSIONS.contains(extension.toLowerCase());
    }

    // Method to check if the extension is for an image file
    public static boolean isImage(String extension) {
        return IMAGE_EXTENSIONS.contains(extension.toLowerCase());
    }

    // Method to convert a comma-separated string to a List of Strings
    public static List<String> convertCommaSeparatedToList(String commaSeparated) {
        if (!CommonUtils.isValidString(commaSeparated)) {
            return List.of(); // Return empty list if input is not valid
        }
        String[] array = commaSeparated.split(",");
        if (array.length > 0) {
            List<String> list = new ArrayList<>();
            for (String s : array) {
                list.add(s.trim());
            }
            return list;
        }
        return List.of();
    }

    public static List<Long> convertCommaSeparatedToLongList(String commaSeparated) {
        if (!CommonUtils.isValidString(commaSeparated)) {
            return List.of(); // Return empty list if input is not valid
        }
        String[] array = commaSeparated.split(",");
        if (array.length > 0) {
            List<Long> list = new ArrayList<>();
            for (String s : array) {
                if (CommonUtils.isValidString(s)) {
                    list.add(Long.parseLong(s.trim()));
                }
            }
            return list;
        }
        return List.of();
    }

    // Method to convert a comma-separated string to a List of Integers
    public static List<Integer> convertCommaSeparatedToIntList(String commaSeparated) {
        List<String> stringList = convertCommaSeparatedToList(commaSeparated);
        return stringList.stream() // Filter out invalid integers
                .map(Integer::parseInt) // Convert each valid string to Integer
                .collect(Collectors.toList());
    }

    // Method to convert a string to a String array
    public static String[] convertStringToArray(String input) {
        if (!CommonUtils.isValidString(input)) {
            return new String[0]; // Return empty array if input is not valid
        }
        return input.split("\\s*,\\s*"); // Split by comma
    }

    // Method to convert a comma-separated string to an Integer array
    public static Integer[] convertCommaSeparatedToIntArray(String commaSeparated) {
        List<Integer> intList = convertCommaSeparatedToIntList(commaSeparated);
        return intList.toArray(new Integer[0]); // Convert List to Integer array
    }

    public static Integer getInteger(String value) {
        try {
            return StringUtils.isNotBlank(value) ? Integer.parseInt(value) : null;
        } catch (NumberFormatException e) {
            System.err.println("Invalid integer value: " + value);
            return null;
        }
    }

    public static Instant getInstantTimeByString(String date) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        // Parse the string to LocalDateTime
        LocalDateTime localDateTime = LocalDateTime.parse(date, formatter);

        // Convert LocalDateTime to Instant with UTC offset
        Instant instant = localDateTime.toInstant(ZoneOffset.UTC);
        return instant;
    }

    public static Instant getCancellationTime(String pickupScheduledDate) {
        // Define the formatter according to the input string format
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        // Parse the string to LocalDateTime
        LocalDateTime scheduledDateTime = LocalDateTime.parse(pickupScheduledDate, formatter);

        // Subtract 4 hours
        LocalDateTime updatedDateTime = scheduledDateTime.minus(4, ChronoUnit.HOURS);
        // Convert LocalDateTime to Instant with UTC offset
        Instant instant = updatedDateTime.toInstant(ZoneOffset.UTC);
        return instant;

    }

    public static String getCurrentISTTime(String format) {
        String formattedDateTime = null;

        // If format is provided
        if (format != null) {
            // Get current time in IST
            ZonedDateTime now = ZonedDateTime.now(ZoneId.of("Asia/Kolkata"));

            // Define the desired format
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);

            // Format the current date and time using the formatter
            formattedDateTime = now.format(formatter);
        } else {
            // Define the default format
            ZonedDateTime now = ZonedDateTime.now(ZoneId.of("Asia/Kolkata"));
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

            // Format the current date and time using the formatter
            formattedDateTime = now.format(formatter);
        }

        return formattedDateTime;
    }

    // Method to get a Boolean from request parameter
    public static Boolean getBoolean(String value) {
        if (StringUtils.isNotBlank(value)) {
            return Boolean.parseBoolean(value.trim());
        }
        return null;
    }

    // Method to get a Double from request parameter
    public static Double getDouble(String value) {
        try {
            return StringUtils.isNotBlank(value) ? Double.parseDouble(value) : null;
        } catch (NumberFormatException e) {
            System.err.println("Invalid double value: " + value);
            return null;
        }
    }

    // Optional: Method to get a Long from request parameter
    public static Long getLong(String value) {
        try {
            return StringUtils.isNotBlank(value) ? Long.parseLong(value) : null;
        } catch (NumberFormatException e) {
            System.err.println("Invalid long value: " + value);
            return null;
        }
    }

    public static String getUniqueId() {
        int length = 6;
        String characters = "AbCDeFgHiIjKkMlmNOnopqrQSstRuXVvwWxYXyZz";
        Random random = new Random();
        StringBuilder randomString = new StringBuilder(length);
        randomString.append(System.currentTimeMillis());
        for (int i = 0; i < length; i++) {
            int index = random.nextInt(characters.length());
            randomString.append(characters.charAt(index));
        }
        return randomString.toString();
    }

    public static String getStringFromInstant(Instant instant, DateTimeFormatter formatter) {
        if (instant == null || formatter == null) {
            throw new IllegalArgumentException("Instant and formatter must not be null");
        }
        return formatter.withZone(ZoneId.systemDefault()).format(instant);
    }

    public static String getDomain(HttpServletRequest request) {
        return getDomain(request, false);
    }

    public static String getDomain(HttpServletRequest request, boolean isDomainMandatory) {
        String domain = null;
        String origin = request.getHeader("Origin");
        String referer = request.getHeader("Referer");

        // Check for both headers and return accordingly
        if (CommonUtils.isValidString(origin)) {
            domain = origin;
        }
        if (!CommonUtils.isValidString(domain) && CommonUtils.isValidString(referer)) {
            domain = referer;
        }
        if (isDomainMandatory && !CommonUtils.isValidString(domain)) {
            throw new RDBaseException("Domain mandatory parameter must not be empty", HttpStatus.BAD_REQUEST.value());
        }
        return domain;
    }

    // Utility method to round a Double to nearest whole number
    public static Double roundDecimals(Double value) {
        if (value == null) return null;
        else {
            BigDecimal bdPrice = BigDecimal.valueOf(value).setScale(0, RoundingMode.HALF_UP);
            return bdPrice.doubleValue();
        }

    }

    public static Double roundDecimalsToTwoPlaces(Double value) {
        if (value == null) return null;
        else {
            BigDecimal bdPrice = BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
            return bdPrice.doubleValue();
        }

    }

    public static Boolean returnBooleanValueBasedOnString(String value) {
        if (value == null) return null;
        else {
            switch (value) {
                case "Yes":
                    return true;
                case "No":
                    return false;
                default:
                    return null;
            }
        }
    }


    public static String createSignature(String payload) throws Exception {
        Mac sha256HMAC = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKeySpec = new SecretKeySpec(SIGNATURE_KEY.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        sha256HMAC.init(secretKeySpec);

        // Compute the HMAC-SHA256 hash
        byte[] hash = sha256HMAC.doFinal(payload.getBytes(StandardCharsets.UTF_8));

        // Convert the hash to hexadecimal string
        return bytesToHex(hash);
    }

    // Helper method to convert byte array to hex string
    public static String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder(2 * bytes.length);
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');  // Add leading zero if needed
            hexString.append(hex);
        }
        return hexString.toString();
    }

    public static boolean verifySignature(String payload, String signature) throws Exception {
        String generatedSignature = createSignature(payload);
        logger.info("Generated Signature: {}", generatedSignature);
        logger.info("Signature: {}", signature);
        return generatedSignature.equals(signature);
    }

    public static String generateOTP() {
        int otpLength = 6;
        SecureRandom secureRandom = new SecureRandom();
        String characters = "0123456789";

        return secureRandom.ints(otpLength, 0, characters.length())
                .mapToObj(characters::charAt)
                .collect(StringBuilder::new, StringBuilder::append, StringBuilder::append)
                .toString();
    }

    public static String getFormatedDate(Instant estimatedTime, String format, Boolean excludeTime, String timeZone) {
        // Set default values if parameters are null
        if (format == null) {
            format = "dd-MM-yyyy";
        }
        if (excludeTime == null) {
            excludeTime = true;
        }
        if (timeZone == null) {
            timeZone = "Asia/Kolkata"; // Default to IST
        }

        // Adjust format if time needs to be included
        if (!excludeTime) {
            format += " HH:mm:ss";
        }

        // Create a formatter with the specified format
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);

        // Convert Instant to ZonedDateTime using the provided or default time zone
        ZonedDateTime dateTime = estimatedTime.atZone(ZoneId.of(timeZone));

        // Return the formatted date string
        return dateTime.format(formatter);
    }

    //create and update file

    public static void createOrUpdateFile(String filePath, String... message) {
        try {
            if (message != null) {
                StringBuilder data = new StringBuilder();
                data.append(getCurrentISTTime("dd-MM-yyyy hh:mm")).append(System.lineSeparator());
                for (String m : message) {
                    data.append(m).append(System.lineSeparator()); //line separator used \n \r based on the operating system. it is platform independent
                }
                data.append("----------------------------------------------------").append(System.lineSeparator());

                // Check if the file exists
                Path path = Paths.get(filePath);

                // Get the directory part of the path (the parent directory)
                Path directory = path.getParent();

                // Ensure the directory exists or create it
                if (directory != null && !Files.exists(directory)) {
                    Files.createDirectories(directory);
                    System.out.println("Directory created: " + directory.toAbsolutePath());
                }

                // Ensure the file exists or create it
                if (!Files.exists(path)) {
                    Files.write(path, data.toString().getBytes(), StandardOpenOption.CREATE);
                    System.out.println("File created and data written: " + path.toAbsolutePath());
                } else {
                    // Append data if the file exists
                    Files.write(path, data.toString().getBytes(), StandardOpenOption.APPEND);
                    System.out.println("File exists. Data appended: " + path.toAbsolutePath());
                }
                logger.info("Data written successfully to " + path);
//                 this is also a way to do it
//                String content = "This is my content.";
//                System.out.println("-".repeat(content.length()));
//                System.out.println(content);
//                System.out.println("-".repeat(content.length()));
            }
        } catch (Exception e) {
            logger.error("Error in write file", e);
        }
    }

    public static boolean isValidMultipleStrings(RDClause clause, String... values) {
        if (clause == null) {
            throw new NullPointerException("Clause can not be null");
        }
        if (values != null && values.length > 0) {
            int flag = 0;
            for (String value : values) {
                if (CommonUtils.isValidString(value)) {
                    if (RDClause.AND == clause) {
                        flag++;
                    } else if (RDClause.OR == clause) {
                        flag = values.length;
                        break;
                    }
                }
            }
            if (flag == values.length) {
                return true;
            }
        }
        return false;
    }

    // format address

    public static String formatAddress(String address, String district, String state, String pincode) {
        StringBuilder formattedAddress = new StringBuilder();

        if (isValidString(address)) {
            formattedAddress.append(address).append("\n");
        }
        if (isValidString(district)) {
            formattedAddress.append(district).append("\n");
        }
        if (isValidString(state)) {
            formattedAddress.append(state).append("\n");
        }
        if (CommonUtils.isValidString(pincode)) {
            formattedAddress.append(pincode);
        }
        return formattedAddress.toString().trim();
    }

    public static int countOccurredValue(String inputString, String value) {
        if (inputString == null || value == null || value.isEmpty()) {
            return 0; // Return 0 if input or value is invalid
        }

        // Create a regular expression pattern to match the value
        Pattern pattern = Pattern.compile(Pattern.quote(value)); // To escape any special characters in the value
        Matcher matcher = pattern.matcher(inputString);

        int count = 0;
        while (matcher.find()) {
            count++;
        }
        return count;
    }

    public static int randomNumberGenerator(int range) {
        int effectiveRange = Math.max(range, 1);
        return ThreadLocalRandom.current().nextInt(1, effectiveRange + 1); // Generates a random number from 1 to the range (inclusive)
    }

    public static RDAuthenticationResponse authenticateAndGenerateResponse(UserDetails userDetails, String rawPassword,
                                                                           String rolesString, String firstName, String lastName, String email, PasswordEncoder passwordEncoder, RDJwtService jwtService
    ) {
        if (!passwordEncoder.matches(rawPassword, userDetails.getPassword())) {
            throw new RDBaseException("Incorrect username or password.", HttpStatus.BAD_REQUEST.value());
        }

        HashMap<String, Object> claims = new HashMap<>();
        claims.put("role", rolesString);
        String token = jwtService.generateToken(userDetails, claims);

        return new RDAuthenticationResponse(firstName, lastName, email, null, token);
    }

    public static String extractLast10Digits(String numberWithCountryCode) {
        if (!CommonUtils.isValidString(numberWithCountryCode)) {
            return null;
        }

        // Remove any non-digit characters
        String sanitizedNumber = numberWithCountryCode.replaceAll("\\D", "");

        // Get the last 10 digits if the number length is at least 10
        if (sanitizedNumber.length() >= 10) {
            return sanitizedNumber.substring(sanitizedNumber.length() - 10);
        } else {
            throw new IllegalArgumentException("Invalid mobile number: less than 10 digits");
        }
    }

    public static List<Long> parseToLongList(String commaSeparated) {
        return Arrays.stream(commaSeparated.split(","))
                .map(Long::parseLong)
                .collect(Collectors.toList());
    }

    public static String removeInvalidXMLChars(String input) {
        if (input == null) return null;
        return input.replaceAll("[^\\u0009\\u000A\\u000D\\u0020-\\uD7FF\\uE000-\\uFFFD]", "");
    }
}