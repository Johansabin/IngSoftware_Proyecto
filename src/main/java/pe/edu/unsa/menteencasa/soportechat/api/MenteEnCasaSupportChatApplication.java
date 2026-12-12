package pe.edu.unsa.menteencasa.soportechat.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {
        "pe.edu.unsa.menteencasa"
})
public class MenteEnCasaSupportChatApplication {

    public static void main(String[] args) {
        SpringApplication.run(MenteEnCasaSupportChatApplication.class, args);
    }
}
