package e_one_dot.backend.controller;

import e_one_dot.backend.service.MyCosmeticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/my-cosmetics")
public class MyCosmeticsController {
    private final MyCosmeticsService myCosmeticsService;

}
