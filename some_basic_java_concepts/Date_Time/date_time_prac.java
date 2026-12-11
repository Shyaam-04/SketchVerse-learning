package Date_Time;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class date_time_prac {
    public static void main(String args[])
    {
        //to get date: (LocalDate)
        LocalDate date = LocalDate.now();
        System.out.println("Current date: "+ date);

        //to get current time: (LocalTime)
        LocalTime time = LocalTime.now();
        System.out.println("Current time: "+time);

        //to get date and time simultaneously
        LocalDateTime dateTime = LocalDateTime.now();
        System.out.println("Current date and time: "+dateTime);

        //if we want to display custom format for date and time
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        String newDateTime = dateTime.format(formatter);
        System.out.println("Custom format of present date and time: "+newDateTime);

        //if we want to set a date instead of getting current date
        LocalDate custom_date = LocalDate.of(2026, 12, 8);
        System.out.println("The date we set is: "+custom_date);
        LocalDateTime custom_dateTime_1 = LocalDateTime.of(2026, 12, 8, 19, 30, 0);
        System.out.println("The date and time we set was: "+custom_dateTime_1);
        LocalDateTime custom_dateTime_2 = LocalDateTime.of(2026, 12, 9, 19, 30, 0);

        //to check if 2 dates are before or after one another
        //isBefore(), isAfter(), isEqual()
        if(custom_dateTime_1.isBefore(custom_dateTime_2))
        {
            System.out.println(custom_dateTime_1 + " is before "+ custom_dateTime_2);
        }

        if (custom_dateTime_1.isEqual(custom_dateTime_2))
        {
            System.out.println("Both the date and times are equal");
        }


    }
    
    
}
