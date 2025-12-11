package com.fitness.ai.controller;

import com.fitness.ai.model.*;
import com.fitness.ai.repository.*;
import com.fitness.ai.service.MlService;
import com.fitness.ai.config.JwtUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;


@RestController
public class ApiController {

    private final UserRepository userRepo;
    private final RecommendationRepository recRepo;
    private final MlService ml;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public ApiController(UserRepository u, RecommendationRepository r, MlService m, JwtUtil j) {
        this.userRepo = u; this.recRepo = r; this.ml = m; this.jwtUtil = j;
    }

    @PostMapping("/auth/register")
    public String register(@RequestBody RegisterRequest req) {
        if (userRepo.findByEmail(req.email).isPresent()) return "Email exists";
        User u = new User();
        u.setEmail(req.email);
        u.setPassword(encoder.encode(req.password));
        u.setAge(req.age);
        u.setWeight(req.weight);
        u.setGoal(req.goal);
        userRepo.save(u);
        return jwtUtil.generateToken(u.getEmail());
    }

    @PostMapping("/auth/login")
    public String login(@RequestBody LoginRequest req) {
        return userRepo.findByEmail(req.email)
                .filter(u -> encoder.matches(req.password, u.getPassword()))
                .map(u -> jwtUtil.generateToken(u.getEmail()))
                .orElse("Bad credentials");
    }

    @PostMapping("/recommend/workout")
    public WorkoutResponse workout(@RequestHeader("Authorization") String header) {
        String email = jwtUtil.extractUsername(header.substring(7));
        User u = userRepo.findByEmail(email).orElseThrow();
        String ex = ml.predictWorkout(u.getAge(), u.getWeight(), u.getGoal());
        WorkoutResponse res = new WorkoutResponse();
        res.exercise = ex;
        res.sets = 3;
        res.reps = 15;
        res.calories = 200;
        res.rationale = "Based on your profile";

        // save to history
        Recommendation r = new Recommendation();
        r.setUser(u);
        r.setType("workout");
        r.setContent(ex);
        recRepo.save(r);
        return res;
    }

    @GetMapping("/history")
    public java.util.List<Recommendation> history(@RequestHeader("Authorization") String header) {
        String email = jwtUtil.extractUsername(header.substring(7));
        User u = userRepo.findByEmail(email).orElseThrow();
        return recRepo.findByUser(u);
    }
}