package ptf.si.ep.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ptf.si.ep.dto.ProizvodDto;
import ptf.si.ep.dto.ProizvodRequest;
import ptf.si.ep.service.PreporukaService;
import ptf.si.ep.service.ProizvodService;

import java.util.List;

@RestController
@RequestMapping("/api/proizvodi")
@RequiredArgsConstructor
public class ProizvodController {

    private final ProizvodService proizvodService;
    private final PreporukaService preporukaService;

    @GetMapping
    public List<ProizvodDto> getAll(@RequestParam(required = false) String naziv,
                                    @RequestParam(required = false) Long kategorijaId) {
        return proizvodService.findAll(naziv, kategorijaId);
    }

    @GetMapping("/{id}")
    public ProizvodDto getById(@PathVariable Long id) {
        return proizvodService.findById(id);
    }

    @GetMapping("/pred-nestankom")
    public List<ProizvodDto> getPredNestankom(@RequestParam(defaultValue = "10") int prag) {
        return proizvodService.findPredNestankom(prag);
    }

    @GetMapping("/najprodavaniji")
    public List<ProizvodDto> getNajprodavanije(@RequestParam(defaultValue = "5") int limit) {
        return proizvodService.findNajprodavanije(limit);
    }
    @GetMapping("/{id}/preporuke")
    public List<ProizvodDto> getPreporuke(@PathVariable Long id,
                                          @RequestParam(defaultValue = "kupci") String tip,
                                          @RequestParam(defaultValue = "4") int limit) {
        proizvodService.findById(id); // 404 ako proizvod ne postoji
        return switch (tip) {
            case "kupci" -> preporukaService.kupciKojiSuKupiliKupiliSu(id, limit);
            case "slicni" -> preporukaService.slicniProizvodi(id, limit);
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tip mora biti kupci ili slicni");
        };
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProizvodDto create(@Valid @RequestBody ProizvodRequest request) {
        return proizvodService.create(request);
    }

    @PutMapping("/{id}")
    public ProizvodDto update(@PathVariable Long id, @Valid @RequestBody ProizvodRequest request) {
        return proizvodService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        proizvodService.delete(id);
    }
}
