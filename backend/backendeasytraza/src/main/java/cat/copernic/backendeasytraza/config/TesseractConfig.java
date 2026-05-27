package cat.copernic.backendeasytraza.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import net.sourceforge.tess4j.Tesseract;

@Configuration
public class TesseractConfig {
    
    @Bean
    public Tesseract tesseract() {
        Tesseract t = new Tesseract();
        t.setDatapath("/usr/share/tessdata");
        t.setLanguage("spa");
        return t;
    }
}
