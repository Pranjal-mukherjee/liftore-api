package com.liftore.apis.component;

import com.liftore.apis.dto.common.RDProductPriceShareDto;
import com.liftore.apis.entity.RDSeller;
import com.liftore.apis.enums.RDDeliveryServices;
import com.liftore.apis.enums.RDSellerType;
import com.liftore.apis.exception.RDBaseException;
import org.springframework.http.HttpStatus;

import java.util.*;

public class RDPriceCalculator {
    // Map of weight brackets to maximum prices
    private static final NavigableMap<Double, Integer> weightToPriceMap = new TreeMap<>();
    public static final double CODE_CHARGE = 20.0;
    private static final double SHOPPERCE_BEARABLE_PERCENTAGE = 30.0;

    static {
        // Initialize weight brackets with max charges
        weightToPriceMap.put(0.1, 70);
        weightToPriceMap.put(0.5, 105);
        weightToPriceMap.put(0.7, 200);
        weightToPriceMap.put(1.0, 206);
        weightToPriceMap.put(1.5, 204);
        weightToPriceMap.put(1.7, 204);
        weightToPriceMap.put(2.0, 204);
        weightToPriceMap.put(2.5, 279);
        weightToPriceMap.put(3.0, 279);
        weightToPriceMap.put(4.0, 296);
        weightToPriceMap.put(5.0, 296);
        weightToPriceMap.put(7.0, 385);
        weightToPriceMap.put(10.0, 499);
        weightToPriceMap.put(15.0, 731);
        weightToPriceMap.put(20.0, 900);
        weightToPriceMap.put(30.0, 1336);
        weightToPriceMap.put(40.0, 2183);
        weightToPriceMap.put(50.0, 2717);
    }

    private static final double[][] DISCOUNT_SLABS = {
            {2000, 0.20},     // Up to INR 2,000: 20% off
            {10000, 0.14},    // INR 2,001 to INR 10,000: 14% off
            {25000, 0.08},    // INR 10,001 to INR 25,000: 8% off
            {Double.MAX_VALUE, 0.06} // Above INR 25,001: 6% off
    };

    public static final Double ONLINE_PAYMENT_CHARGE = 2.36;

    public static double estimateShippingCost(double weight) {
        // If weight is within the map, use exact or interpolated value
        if (weight <= 50.0) {
            return getInterpolatedCost(weight);
        }

        // If weight is above 50 kg, use extrapolation based on a per kg rate from the largest weights
        return extrapolateCost(weight);
    }

    private static double getInterpolatedCost(double weight) {
        // Check for exact match
        if (weight == 0.0) {
            return 1.0;
        }
        if (weightToPriceMap.containsKey(weight)) {
            return weightToPriceMap.get(weight) * 0.85;
        }

        // Get the closest lower and higher weights
        Double lowerWeight = weightToPriceMap.floorKey(weight);
        Double higherWeight = weightToPriceMap.ceilingKey(weight);

        if (lowerWeight == null || higherWeight == null) {
            throw new IllegalArgumentException("Weight out of range");
        }

        // Get the prices associated with these weights
        int lowerPrice = weightToPriceMap.get(lowerWeight);
        int higherPrice = weightToPriceMap.get(higherWeight);

        // Perform linear interpolation
        double interpolatedPrice = lowerPrice + ((weight - lowerWeight) / (higherWeight - lowerWeight)) * (higherPrice - lowerPrice);

        // Apply the 85% reduction factor
        return interpolatedPrice * 0.85;
    }

    private static double extrapolateCost(double weight) {
        // Find the rate-per-kg increment in the higher ranges to use for extrapolation
        double baseWeight1 = 40.0;
        double baseWeight2 = 50.0;
        double cost1 = weightToPriceMap.get(baseWeight1);
        double cost2 = weightToPriceMap.get(baseWeight2);

        // Calculate the incremental cost per kg in the high range
        double ratePerKg = (cost2 - cost1) / (baseWeight2 - baseWeight1);

        // Calculate cost for weights above 50 kg
        double additionalCost = (weight - 50) * ratePerKg;
        double estimatedCost = cost2 + additionalCost;

        // Apply the 85% reduction factor
        return estimatedCost * 0.85;
    }

//    public static Double getShippingCost(double price, double shippingCost, Double sellerPercentage, boolean isFixedCommission) {
//        RDProductPriceShareDto shippingDetails = calculateProductPrices(price, shippingCost, sellerPercentage, isFixedCommission);
//        return shippingDetails.getShippingCostAmount();
//    }

//    public static RDProductPriceShareDto calculateProductPrices(double price, Double shippingCost, Double sellerPercentage, boolean isFixedCommission) {
//
//        double mrp = price;
//        if (sellerPercentage == null) {
//            sellerPercentage = 70.0;
//        }
//
//        double sellerPriceAmount = 0.0;
//        double paymentGatewayChargeAmount = 0.0;
//        double logisticCostAmount = 0.0;
//        double shopProfitAmount = 0.0;
//        double shopperceProfitAmount = 0.0;
//
//
//        //extract seller price and store
//        if (isFixedCommission) {
//            sellerPriceAmount = (price * sellerPercentage) / 100;
//        } else {
//            sellerPriceAmount = calculateSellerPrice(price);
//        }
//        price -= sellerPriceAmount;
//
//        //calculate payment gateway cost
//        paymentGatewayChargeAmount = mrp * (ONLINE_PAYMENT_CHARGE / 100.0);
//        price -= paymentGatewayChargeAmount;
//
//        if (shippingCost != null) {
//            if (price > 100 && shippingCost < (price - 50)) {
//                shippingCost = 0.0;
//            } else {
//                shopperceProfitAmount = price / 2;
//                shopProfitAmount = shopperceProfitAmount;
//                if (shopperceProfitAmount > 0) {
//                    double bearableAmount = 0.0;
//                    if (price <= 500) {
//                        bearableAmount = shopperceProfitAmount / 4;
//                    } else {
//                        bearableAmount = shopperceProfitAmount / 3;
//                    }
//                    if (bearableAmount > 0) {
//                        shippingCost -= bearableAmount;
//                    }
//                }
//            }
//            logisticCostAmount = CommonUtils.roundDecimals(shippingCost);
//        } else {
//            logisticCostAmount = 0.0;
//        }
//        return new RDProductPriceShareDto(sellerPriceAmount, logisticCostAmount, paymentGatewayChargeAmount, shopProfitAmount, shopperceProfitAmount, true);
//
//    }

    public static void main(String[] args) {
        Integer[] amounts = new Integer[]{
                100,
                2001,
                10001,
                25000,
                25001,
                50000,
                100000
        };
        Arrays.stream(amounts).forEach(amount -> {
            System.out.println("Product start amount : " + amount);
            //System.out.println("Calculating price " + calculatePrice(amount, (amount * 0.7)));
            System.out.println();
            System.out.println("Product end amount : " + amount);
            System.out.println();
            System.out.println();
        });
    }

    public static RDProductPriceShareDto calculatePrice(double price, double sellerPriceAmount, String paymentType, RDSeller seller, RDDeliveryServices deliveryServices) {
        RDSellerType sellerType = seller.getSellerType();
        double shippingCostAmount = 0.0;
        double paymentGatewayChargeAmount = 0.0;
        if (RDSellerType.COMMISSION_X.equals(sellerType)) {

            if (price == 0 && sellerPriceAmount == 0) {
                throw new RDBaseException("Price or Seller Price not found", HttpStatus.INTERNAL_SERVER_ERROR.value());
            }

            double mrp = price;


            price -= sellerPriceAmount;

            //calculate payment gateway cost
            if (!"CASH".equalsIgnoreCase(paymentType)) {
                paymentGatewayChargeAmount = mrp * (ONLINE_PAYMENT_CHARGE / 100.0);
                price -= paymentGatewayChargeAmount;

            }
            shippingCostAmount = (price * SHOPPERCE_BEARABLE_PERCENTAGE) / 100;
            return new RDProductPriceShareDto(shippingCostAmount, paymentGatewayChargeAmount, null, null);
        } else {
            Double profitAmount = (price * seller.getShopperceCommissionPercentage()) / 100;
            //price -= profitAmount;
            if ((!"CASH".equalsIgnoreCase(paymentType))) {
                paymentGatewayChargeAmount = price * (ONLINE_PAYMENT_CHARGE / 100.0);
            }

            //price -= paymentGatewayChargeAmount;
            Integer sellerBearablePercentage = seller.getSellerBearableLogisticPercentage();
            shippingCostAmount = (price * sellerBearablePercentage) / 100.0;
            return new RDProductPriceShareDto(shippingCostAmount, paymentGatewayChargeAmount, profitAmount / 2, profitAmount / 2);

        }
    }
}