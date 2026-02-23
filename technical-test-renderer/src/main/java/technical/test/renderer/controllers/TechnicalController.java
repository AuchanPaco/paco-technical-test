package technical.test.renderer.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import technical.test.renderer.facades.FlightFacade;
import technical.test.renderer.viewmodels.FlightViewModel;

import java.util.UUID;

@Controller
@RequestMapping
@RequiredArgsConstructor
@Slf4j
public class TechnicalController {

    @Autowired
    private FlightFacade flightFacade;

    @GetMapping
    public Mono<String> getMarketPlaceReturnCouponPage(
        @RequestParam(required = false) String origin,
        @RequestParam(required = false) String destination,
        @RequestParam(required = false) Double minPrice,
        @RequestParam(required = false) Double maxPrice,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "6") int size,
        @RequestParam(required = false) String sort,
        final Model model,
        final ServerWebExchange exchange
    ) {
        boolean noFilter = (origin == null || origin.isBlank())
            && (destination == null || destination.isBlank())
            && (minPrice == null)
            && (maxPrice == null)
            && (sort == null || sort.isBlank())
            && page == 0;

        Flux<FlightViewModel> flux = noFilter
            ? flightFacade.getFlights()
            : flightFacade.getFlights(origin, destination, minPrice, maxPrice, page, size, sort);

        return flux.collectList()
            .doOnNext(flights -> {
                model.addAttribute("flights", flights);
                model.addAttribute("origin", origin);
                model.addAttribute("destination", destination);
                model.addAttribute("minPrice", minPrice);
                model.addAttribute("maxPrice", maxPrice);
                model.addAttribute("page", page);
                model.addAttribute("size", size);
                model.addAttribute("sort", sort);

                boolean hasNext = flights.size() == size;
                int prevPage = Math.max(page - 1, 0);
                int nextPage = hasNext ? page + 1 : page;
                model.addAttribute("hasNext", hasNext);
                model.addAttribute("prevPage", prevPage);
                model.addAttribute("nextPage", nextPage);

                ServerHttpRequest request = exchange.getRequest();
                String rawQuery = request.getURI().getRawQuery();
                String currentQuery = (rawQuery == null || rawQuery.isBlank()) ? "" : "?" + rawQuery;
                model.addAttribute("currentQuery", currentQuery);
            })
            .thenReturn("pages/index");
    }

    @GetMapping("/flights/{id}")
    public Mono<String> getFlightDetail(@PathVariable String id,
        final Model model,
        final ServerWebExchange exchange) {
        ServerHttpRequest request = exchange.getRequest();
        String rawQuery = request.getURI().getRawQuery();
        String currentQuery = (rawQuery == null || rawQuery.isBlank()) ? "" : "?" + rawQuery;

        return flightFacade.getFlight(id)
            .switchIfEmpty(Mono.error(new IllegalArgumentException("Vol introuvable: " + id)))
            .doOnNext(flight -> {
                model.addAttribute("flight", flight);
                model.addAttribute("currentQuery", currentQuery);
            })
            .thenReturn("pages/flight-details");
    }

    @GetMapping("/new")
    public Mono<String> showCreateFlightForm(Model model) {
        model.addAttribute("flight", new FlightViewModel());
        return Mono.just("pages/flight-creation");
    }

    @PostMapping("/new")
    public Mono<String> createFlight(@ModelAttribute FlightViewModel flight) {
        return flightFacade.createFlight(flight)
            .map(created -> "redirect:/flights/" + created.getId())
            .onErrorReturn("redirect:/new");
    }
}