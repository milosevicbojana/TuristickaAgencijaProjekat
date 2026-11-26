package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import com.example.demo.service.AranzmanService;
import com.example.demo.service.KomentarService;
import com.example.demo.service.OcenaService;

import jakarta.servlet.http.HttpSession;
import model.Aranzman;
import model.Komentar;
import model.Korisnik;
import model.Ocena;

@Controller
public class KomentarController {

    @Autowired
    private AranzmanService aranzmanService;

    @Autowired
    private KomentarService komentarService;

    @Autowired
    private OcenaService ocenaService;
    
    @PostMapping("/korisnik/dodajKomentarOcenu/{id}")
    public String dodajKomentarOcenu(@PathVariable Long id, @RequestParam String sadrzaj, @RequestParam int vrednost, HttpSession session) {

        Korisnik korisnik = (Korisnik) session.getAttribute("ulogovan");

        Aranzman aranzman = aranzmanService.pronadjiPoId(id);

        Komentar komentar = new Komentar();
        komentar.setSadrzaj(sadrzaj);
        komentar.setKorisnik(korisnik);
        komentar.setAranzman(aranzman);
        komentarService.sacuvaj(komentar);

        Ocena ocena = new Ocena();
        ocena.setVrednost(vrednost);
        ocena.setKorisnik(korisnik);
        ocena.setAranzman(aranzman);
        ocenaService.sacuvaj(ocena);

        return "redirect:/aranzman/" + id;
    }
}
