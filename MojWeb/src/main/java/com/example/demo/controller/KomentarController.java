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

        // Dobavi ulogovanog korisnika iz sesije
        Korisnik korisnik = (Korisnik) session.getAttribute("ulogovan");

        // Pronadji aranžman po ID
        Aranzman aranzman = aranzmanService.pronadjiPoId(id);
//        if (aranzman == null) {
//            return "redirect:/korisnici/user";
//        }

        // Dodaj komentar
        Komentar komentar = new Komentar();
        komentar.setSadrzaj(sadrzaj);
        komentar.setKorisnik(korisnik);
        komentar.setAranzman(aranzman);
        komentarService.sacuvaj(komentar);

        // Dodaj ocenu
        Ocena ocena = new Ocena();
        ocena.setVrednost(vrednost);
        ocena.setKorisnik(korisnik);
        ocena.setAranzman(aranzman);
        ocenaService.sacuvaj(ocena);

        // Preusmeri nazad na detalje aranžmana – novi komentar i ocena će odmah biti vidljivi
        return "redirect:/aranzman/" + id;
    }
}
