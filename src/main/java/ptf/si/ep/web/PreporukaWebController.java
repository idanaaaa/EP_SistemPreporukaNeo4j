package ptf.si.ep.web;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ptf.si.ep.service.GrafSinhronizacija;

@Controller
@RequestMapping("/preporuke")
@RequiredArgsConstructor
public class PreporukaWebController {

    private final GrafSinhronizacija grafSinhronizacija;

    // Samo ADMIN (SecurityConfig). Briše graf i gradi ga ponovo iz MySQL-a
    @PostMapping("/sinhronizuj")
    public String sinhronizuj(RedirectAttributes redirect) {
        try {
            int[] broj = grafSinhronizacija.sinhronizujSve();
            redirect.addFlashAttribute("poruka",
                    "Neo4j je sinhronizovan: " + broj[0] + " proizvoda, " + broj[1] + " narudžbi.");
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("greska", "Sinhronizacija nije uspjela. Je li Neo4j pokrenut? " + e.getMessage());
        }
        return "redirect:/";
    }
}
