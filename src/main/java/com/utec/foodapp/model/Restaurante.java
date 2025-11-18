package com.utec.foodapp.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;
import java.util.Locale;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.DayOfWeek;
import java.time.ZoneId;
import com.utec.foodapp.model.TipoRestaurante;

@Entity
@Table(name = "restaurantes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Restaurante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;
    
    @Column
    private String direccion;
    
    @Column(name = "horario_atencion")
    private String horarioAtencion;
    
    @Column
    private Double latitud;
    
    @Column
    private Double longitud;

    // Indica si el local está dentro del campus universitario
    @Column(name = "dentro_campus")
    private Boolean dentroCampus = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false)
    private TipoRestaurante tipo = TipoRestaurante.RESTAURANTE;

    @OneToOne
    @JoinColumn(name = "admin_id", nullable = false)
    private Usuario admin;
    
    @OneToMany(mappedBy = "restaurante", cascade = CascadeType.ALL)
    private List<Review> reviews;
    @OneToMany(mappedBy = "restaurante", cascade = CascadeType.ALL)
    private List<Plato> platos;

    // Estado "abierto/cerrado" basado en horarioAtencion (heurístico)
    public boolean isAbiertoAhora() {
        try {
            if (horarioAtencion == null || horarioAtencion.isBlank()) return false;
            String h = horarioAtencion.trim().toLowerCase(Locale.ROOT);

            // Día permitido: L-D (todos), L-S (lun-sab), L-V (lun-vie)
            DayOfWeek hoy = LocalDate.now(ZoneId.systemDefault()).getDayOfWeek();
            boolean diaPermitido = true;
            if (h.contains("l-d")) {
                diaPermitido = true;
            } else if (h.contains("l-s")) {
                diaPermitido = hoy != DayOfWeek.SUNDAY;
            } else if (h.contains("l-v")) {
                diaPermitido = hoy != DayOfWeek.SATURDAY && hoy != DayOfWeek.SUNDAY;
            }
            if (!diaPermitido) return false;

            // 24h
            if (h.contains("24h")) return true;

            // Extraer tramo horario ("7am - 10pm", "8:00am - 9:00pm", etc.)
            int sp = h.indexOf(' ');
            String tramo = (sp >= 0) ? h.substring(sp).trim() : h;
            String[] partes = tramo.split("-");
            if (partes.length != 2) return false;
            LocalTime inicio = parseHora(partes[0].trim());
            LocalTime fin = parseHora(partes[1].trim());
            if (inicio == null || fin == null) return false;

            LocalTime ahora = LocalTime.now(ZoneId.systemDefault());
            // Rango normal o cruzando medianoche
            if (!fin.isBefore(inicio)) { // inicio <= fin
                return !ahora.isBefore(inicio) && !ahora.isAfter(fin);
            } else { // cruza medianoche, ej: 8pm - 2am
                return !ahora.isBefore(inicio) || !ahora.isAfter(fin);
            }
        } catch (Exception ignored) {
            return false;
        }
    }

    private static LocalTime parseHora(String s) {
        try {
            String v = s.trim().toLowerCase(Locale.ROOT);
            boolean pm = v.endsWith("pm");
            boolean am = v.endsWith("am");
            v = v.replace("am", "").replace("pm", "").trim();
            String[] hm = v.split(":");
            int h = Integer.parseInt(hm[0]);
            int m = (hm.length > 1) ? Integer.parseInt(hm[1]) : 0;
            if (pm && h < 12) h += 12; // 1pm..11pm -> 13..23
            if (am && h == 12) h = 0;  // 12am -> 00
            return LocalTime.of(h, m);
        } catch (Exception e) {
            return null;
        }
    }
}