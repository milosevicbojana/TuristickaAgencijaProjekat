package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.demo.service.StatistikaService;

@Controller
@RequestMapping("/admin/statistika")
public class StatistikaController {

    @Autowired
    private StatistikaService statistikaService;

    @GetMapping("/statistika")
    public String prikaziStatistiku(Model model) {
        model.addAttribute("rezervacijePoAranzmanu", statistikaService.brojRezervacijaPoAranzmanu());
        model.addAttribute("prihodiPoAranzmanu", statistikaService.prihodiPoAranzmanu());
        return "admin/Statistika";
    }
}
