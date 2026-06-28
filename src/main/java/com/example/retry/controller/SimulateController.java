package com.example.retry.controller;

import com.example.retry.simulator.FailureSimulator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/simulate")
@RequiredArgsConstructor
public class SimulateController {

    private final FailureSimulator failureSimulator;

    // Set how many consecutive failures to inject before the next real call succeeds.
    // Example: POST /simulate/failures/2  → next getAll() will fail twice then succeed on attempt 3
    //          POST /simulate/failures/3  → all 3 attempts fail → @Recover returns empty list
    @PostMapping("/failures/{count}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void setFailures(@PathVariable int count) {
        failureSimulator.reset(count);
    }
}
