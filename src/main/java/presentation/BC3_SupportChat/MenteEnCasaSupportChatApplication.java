package presentation.BC3_SupportChat;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {
        "pe.edu.unsa.menteencasa",
        "presentation.BC3_SupportChat",
        "presentation.BC4_Recomendaciones"
})
public class MenteEnCasaSupportChatApplication {

    public static void main(String[] args) {
        SpringApplication.run(MenteEnCasaSupportChatApplication.class, args);
    }
}
