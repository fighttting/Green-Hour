package dk.greenhour;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class GreenHourApplication {

    public static void main(String[] args) {
        SpringApplication.run(GreenHourApplication.class, args);
    }
}
