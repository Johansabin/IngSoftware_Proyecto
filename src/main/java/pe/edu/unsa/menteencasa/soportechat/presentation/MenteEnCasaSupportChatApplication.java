package pe.edu.unsa.menteencasa.soportechat.presentation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {
        "pe.edu.unsa.menteencasa.soportechat"
})
public class MenteEnCasaSupportChatApplication {

    public static void main(String[] args) {
        SpringApplication.run(MenteEnCasaSupportChatApplication.class, args);
    }
}
