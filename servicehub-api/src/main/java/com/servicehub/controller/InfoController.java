package com.servicehub.controller;
import org.springframework.beans.factory.annotation.Value;import org.springframework.web.bind.annotation.*;import java.util.Map;
@RestController public class InfoController {@Value("${spring.application.name:servicehub-api}")String name;@Value("${app.version:1.0.0}")String version;@GetMapping("/api/v1/info")public Map<String,String> info(){return Map.of("status","UP","version",version,"message","ServiceHub API operacional");}}
