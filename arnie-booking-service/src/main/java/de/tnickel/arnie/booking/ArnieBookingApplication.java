package de.tnickel.arnie.booking;

import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.theme.Theme;
import com.vaadin.flow.theme.lumo.Lumo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@Theme(value = "arnie", variant = Lumo.DARK)
public class ArnieBookingApplication implements AppShellConfigurator {

    public static void main(String[] args) {
        SpringApplication.run(ArnieBookingApplication.class, args);
    }
}
