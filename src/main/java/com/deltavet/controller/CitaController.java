package com.deltavet.controller;

import com.deltavet.model.Cita;
import com.deltavet.model.Cliente;
import com.deltavet.model.Especie;
import com.deltavet.model.EstadoCita;
import com.deltavet.model.Mascota;
import com.deltavet.model.TipoServicio;
import com.deltavet.repository.CitaRepository;
import com.deltavet.repository.ClienteRepository;
import com.deltavet.repository.MascotaRepository;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Controller
@RequestMapping("/citas")
public class CitaController {
    private final CitaRepository citaRepository;
    private final ClienteRepository clienteRepository;
    private final MascotaRepository mascotaRepository;

    public CitaController(
            CitaRepository citaRepository, ClienteRepository clienteRepository, MascotaRepository mascotaRepository) {
        this.citaRepository = citaRepository;
        this.clienteRepository = clienteRepository;
        this.mascotaRepository = mascotaRepository;
    }

    @GetMapping("/")
    public String listar(Model model) {
        model.addAttribute("citas", citaRepository.findAll());
        return "citas/lista";
    }

    @GetMapping("/crear")
    public String crear(Model model) {
        model.addAttribute("cita", new Cita());
        model.addAttribute("servicios", TipoServicio.values());
        model.addAttribute("especies", Especie.values());
        return "citas/crear";
    }

    @PostMapping
    @Transactional
    public String guardar(
            @Valid @ModelAttribute Cita cita,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (!result.hasErrors()
                && citaRepository.existsByFechaHoraAndEstadoNot(cita.getFechaHora(), EstadoCita.CANCELADA)) {
            result.rejectValue("fechaHora", "ocupado", "Este horario ya está ocupado");
        }
        if (result.hasErrors()) {
            model.addAttribute("validacionRealizada", true);
            model.addAttribute("mensajeError", "No se pudo guardar la cita. Revisa los campos marcados.");
            model.addAttribute("servicios", TipoServicio.values());
            model.addAttribute("especies", Especie.values());
            return "citas/crear";
        }

        Cliente cliente = clienteRepository.save(cita.getCliente());
        cita.setCliente(cliente);
        Mascota mascota = cita.getMascota();
        mascota.setCliente(cliente);
        cita.setMascota(mascotaRepository.save(mascota));
        citaRepository.save(cita);
        redirectAttributes.addFlashAttribute("mensajeExito", "La cita se agendó correctamente.");
        return "redirect:/citas/crear";
    }

    @GetMapping("/consultar")
    public String consultar(
            @RequestParam(name = "q", required = false) String consulta,
            @RequestParam(name = "fecha", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            Model model) {
        /* boolean tieneTexto = consulta != null && !consulta.isBlank();
        boolean tieneFecha = fecha != null;
        boolean busquedaRealizada = tieneTexto || tieneFecha; */

        List<Cita> resultados;

        if (fecha != null) {
            LocalDateTime inicio = fecha.atStartOfDay();
            LocalDateTime fin = fecha.atTime(LocalTime.MAX);
            resultados = citaRepository.buscarPorRangoFecha(inicio, fin);
        } else if (consulta != null && !consulta.isBlank()) {
            resultados = citaRepository.buscarPorTermino(consulta.trim());
        } else {
            resultados = citaRepository.findAll();
        }

        model.addAttribute("citas", resultados);
        model.addAttribute("q", consulta);
        model.addAttribute("fecha", fecha);
        return "citas/consultar";
    }
}
