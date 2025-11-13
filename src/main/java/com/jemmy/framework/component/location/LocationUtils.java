package com.jemmy.framework.component.location;

public class LocationUtils {

    // 地球平均半径（单位：千米）
    private static final double EARTH_RADIUS_KM = 6371.0;

    /**
     * 计算两个经纬度点之间的距离（单位：米）
     * @param lat1 点1纬度
     * @param lon1 点1经度
     * @param lat2 点2纬度
     * @param lon2 点2经度
     * @return 距离（米）
     */
    public static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        // 将角度转换为弧度
        double lat1Rad = Math.toRadians(lat1);
        double lon1Rad = Math.toRadians(lon1);
        double lat2Rad = Math.toRadians(lat2);
        double lon2Rad = Math.toRadians(lon2);

        // 经纬度差值
        double deltaLat = lat2Rad - lat1Rad;
        double deltaLon = lon2Rad - lon1Rad;

        // Haversine公式计算
        double a = Math.pow(Math.sin(deltaLat / 2), 2) +
                Math.cos(lat1Rad) * Math.cos(lat2Rad) *
                        Math.pow(Math.sin(deltaLon / 2), 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        // 计算距离
        return EARTH_RADIUS_KM * c * 1000;
    }

    // 单位转换：千米 → 米
    public static double toMeters(double kilometers) {
        return kilometers * 1000;
    }

    // 单位转换：千米 → 英里
    public static double toMiles(double kilometers) {
        return kilometers * 0.621371;
    }
}
