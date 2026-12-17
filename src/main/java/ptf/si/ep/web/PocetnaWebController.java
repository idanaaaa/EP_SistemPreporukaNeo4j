package ptf.si.ep.web;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import ptf.si.ep.security.PrijavljeniKorisnik;
import ptf.si.ep.service.PreporukaService;
import ptf.si.ep.service.ProizvodService;

@Controller
@RequiredArgsConstructor
public class PocetnaWebController {

    private final ProizvodService proizvodService;
    private final PreporukaService preporukaService;

    @GetMapping("/")
    public String pocetna(@AuthenticationPrincipal PrijavljeniKorisnik korisnik, Model model) {
        model.addAttribute("predNestankom", proizvodService.findPredNestankom(10));
        model.addAttribute("najprodavaniji", proizvodService.findNajprodavanije(5));
        if (korisnik != null && !korisnik.isAdmin()) {
            model.addAttribute("preporuceno", preporukaService.zaKupca(korisnik.getId(), 4));
        }
        return "index";
    }
}