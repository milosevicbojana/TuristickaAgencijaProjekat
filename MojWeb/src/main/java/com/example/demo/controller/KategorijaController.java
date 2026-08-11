package com.example.demo.controller;

import com.example.demo.service.KategorijaService;

import model.Kategorija;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class KategorijaController {

    @Autowired
    private KategorijaService kategorijaService;

    @GetMapping("/kategorije")
    public String prikaziSveKategorije(@RequestParam(value = "editId", required = false) Long editId, Model model) {
        model.addAttribute("kategorije", kategorijaService.getKategorije());
        model.addAttribute("editId", editId); // ID kategorije koja se trenutno menja
        return "admin/Kategorije";
    }

    @GetMapping("/dodajKategoriju")
    public String prikaziFormuZaDodavanje(Model model) {
        model.addAttribute("kategorija", new Kategorija());
        return "admin/DodajKategoriju";
    }

    @PostMapping("/sacuvajKategoriju")
    public String sacuvajKategoriju(@ModelAttribute Kategorija kategorija, RedirectAttributes redirectAttributes) {
        kategorijaService.sacuvaj(kategorija);
        redirectAttributes.addFlashAttribute("poruka", "Kategorija je uspešno sačuvana!");
        return "redirect:/admin/kategorije";
    }

    @GetMapping("/izmeniKategoriju/{id}")
    public String izmeniKategoriju(@PathVariable long id, Model model) {
        Kategorija k = kategorijaService.pronadjiPoId(id);
        model.addAttribute("kategorija", k);
        return "admin/DodajKategoriju";
    }

    @GetMapping("/obrisiKategoriju/{id}")
    public String obrisiKategoriju(@PathVariable long id, RedirectAttributes redirectAttributes) {
        boolean obrisano = kategorijaService.obrisi(id);
        if (!obrisano) {
            redirectAttributes.addFlashAttribute("poruka", "Ne možete obrisati kategoriju koja ima aranžmane!");
        } else {
            redirectAttributes.addFlashAttribute("poruka", "Kategorija je uspešno obrisana.");
        }
        return "redirect:/admin/kategorije";
    }
}
