package lk.ijse.backendcountryappsentura.service;

import lk.ijse.backendcountryappsentura.dto.CountryDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CountryService {

    String API_URL =
            "https://restcountries.com/v3.1/all?fields=name,capital,region,population,flags";

    private List<CountryDTO> cachedCountries = new ArrayList<>();
    private long lastFetchTime = 0;

    private final RestTemplate restTemplate = new RestTemplate();

    public List<CountryDTO> getAllCountries() {

        long currentTime = System.currentTimeMillis();

        // Refresh cache every 10 minutes
        if (cachedCountries.isEmpty() || (currentTime - lastFetchTime) > 600000) {
            refreshCache();
        }

        return cachedCountries;
    }

    private void refreshCache() {


        List<Map<String, Object>> response =
                restTemplate.getForObject(API_URL, List.class);

        List<CountryDTO> countries = new ArrayList<>();

        for (Map<String, Object> country : response) {

            Map<String, Object> nameObj = (Map<String, Object>) country.get("name");
            String name = nameObj != null ? (String) nameObj.get("common") : null;

            List<String> capitals = (List<String>) country.get("capital");
            String capital = capitals != null && !capitals.isEmpty() ? capitals.get(0) : null;

            String region = (String) country.get("region");

            Number population = (Number) country.get("population");

            Map<String, Object> flags = (Map<String, Object>) country.get("flags");
            String flag = flags != null ? (String) flags.get("png") : null;

            countries.add(new CountryDTO(
                    name,
                    capital,
                    region,
                    population != null ? population.longValue() : 0,
                    flag
            ));
        }

        cachedCountries = countries;
        lastFetchTime = System.currentTimeMillis();
    }

    public List<CountryDTO> searchCountries(String keyword) {

        return getAllCountries().stream()
                .filter(c ->
                        (c.getName() != null && c.getName().toLowerCase().contains(keyword.toLowerCase())) ||
                                (c.getCapital() != null && c.getCapital().toLowerCase().contains(keyword.toLowerCase())) ||
                                (c.getRegion() != null && c.getRegion().toLowerCase().contains(keyword.toLowerCase()))
                )
                .collect(Collectors.toList());
    }
}