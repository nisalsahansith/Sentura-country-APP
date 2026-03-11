package lk.ijse.backendcountryappsentura.controller;

import lk.ijse.backendcountryappsentura.dto.CountryDTO;
import lk.ijse.backendcountryappsentura.service.CountryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/countries")
@CrossOrigin(origins = "http://localhost:3000")
public class CountryController {

    private final CountryService countryService;

    public CountryController(CountryService countryService) {
        this.countryService = countryService;
    }

    // 1. Fetch Countries
    @GetMapping
    public List<CountryDTO> getCountries() {
        return countryService.getAllCountries();
    }

    // 2. Search Countries
    @GetMapping("/search")
    public List<CountryDTO> searchCountries(@RequestParam String q) {
        return countryService.searchCountries(q);
    }
}