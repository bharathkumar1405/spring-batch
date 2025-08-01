package com.iqvia.cmp.importtool.util;

import org.apache.commons.lang3.StringUtils;
import org.springframework.lang.Nullable;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

public class DateTimeUtil {

    public static String formatDuration(@Nullable Duration duration) {
        if (duration == null || duration.isZero() || duration.isNegative()) {
            return "";
        }
        StringBuilder formattedDuration = new StringBuilder();
        long hours = duration.toHours();
        long minutes = duration.toMinutes();
        long seconds = duration.getSeconds();
        long millis = duration.toMillis();
        formattedDuration.append(hours).append("h ");
        formattedDuration.append(minutes - TimeUnit.HOURS.toMinutes(hours)).append("m ");
        formattedDuration.append(seconds - TimeUnit.MINUTES.toSeconds(minutes)).append("s ");
        //formattedDuration.append(millis - TimeUnit.SECONDS.toMillis(seconds));

        return formattedDuration.toString();
    }

    public static Duration calculateDuration(@Nullable LocalDateTime startTime, @Nullable LocalDateTime endTime) {
        if (startTime == null || endTime == null) {
            return null;
        }
        return Duration.between(startTime, endTime);
    }

    public static Duration getTokenExpiryDuration(String start, String end){
        LocalDateTime startTime =LocalDateTime.parse(start, DateTimeFormatter.RFC_1123_DATE_TIME);
        LocalDateTime endTime = LocalDateTime.parse(end,DateTimeFormatter.RFC_1123_DATE_TIME);
        return Duration.between(startTime,endTime).minusMinutes(1);
    }

    public static Timestamp convertStringToSQLDate(String dateStr) {
        if (StringUtils.isNotBlank(dateStr)) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(Constants.MM_DD_YYYY_HH_MM_SS);
            LocalDateTime localDate = LocalDateTime.parse(dateStr, formatter);
            return Timestamp.valueOf(localDate);
        }
        else
            return null;
    }

    public static String convertLocalDateTimeToDBPattern(LocalDateTime dateStr) {
        if (dateStr!=null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(Constants.MM_DD_YYYY_HH_MM_SS);
            return dateStr.format(formatter);
        } else
            return null;
    }
}
