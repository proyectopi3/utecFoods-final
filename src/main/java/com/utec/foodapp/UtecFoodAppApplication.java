package com.utec.foodapp;

import com.utec.foodapp.model.RolUsuario;
import com.utec.foodapp.model.Usuario;
import com.utec.foodapp.model.Restaurante;
import com.utec.foodapp.repository.UsuarioRepository;
import com.utec.foodapp.repository.RestauranteRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;

@SpringBootApplication
public class UtecFoodAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(UtecFoodAppApplication.class, args);
    }

    @Bean
    @Order(100)
    public CommandLineRunner initData(UsuarioRepository usuarioRepository, 
                                   RestauranteRepository restauranteRepository,
                                   com.utec.foodapp.repository.PlatoRepository platoRepository,
                                   com.utec.foodapp.repository.PedidoRepository pedidoRepository,
                                   com.utec.foodapp.repository.PedidoItemRepository pedidoItemRepository) {
        return args -> {
            if (usuarioRepository.count() == 0) {
                
                // 1. Crear SUPER_ADMIN (Admin de la plataforma) 
                Usuario superAdmin = new Usuario(); 
                superAdmin.setEmail("superadmin@utec.edu.pe"); 
                superAdmin.setPassword("superadmin"); 
                superAdmin.setRol(RolUsuario.SUPER_ADMIN); 
                usuarioRepository.save(superAdmin); 

                // 2. Crear ADMIN de RESTAURANTE 
                Usuario adminResto = new Usuario(); 
                adminResto.setEmail("admin@utec.edu.pe"); 
                adminResto.setPassword("admin"); 
                adminResto.setRol(RolUsuario.RESTAURANTE_ADMIN); 
                usuarioRepository.save(adminResto); // Guardar el usuario primero 

                // 3. Crear el Restaurante y VINCULARLO al admin 
                Restaurante restaurantePrueba = new Restaurante(); 
                restaurantePrueba.setNombre("El Buen Sabor (Prueba)"); 
                restaurantePrueba.setDireccion("Av. UTEC 123"); 
                restaurantePrueba.setHorarioAtencion("L-V 9am - 5pm"); 
                restaurantePrueba.setLatitud(-12.0839); // Coordenadas aprox UTEC 
                restaurantePrueba.setLongitud(-77.0504); 
                restaurantePrueba.setAdmin(adminResto); // <-- ¡LA VINCULACIÓN CLAVE! 
                restauranteRepository.save(restaurantePrueba); 

                // 4. Crear ESTUDIANTE 
                Usuario estudiante = new Usuario(); 
                estudiante.setEmail("alumno@utec.edu.pe"); 
                estudiante.setPassword("alumno"); 
                estudiante.setRol(RolUsuario.ESTUDIANTE); 
                usuarioRepository.save(estudiante); 
                
                // ---- Mock: El Hornero ----
                Usuario adminHornero = new Usuario(); 
                adminHornero.setEmail("admin.hornero@utec.edu.pe"); 
                adminHornero.setPassword("admin"); 
                adminHornero.setRol(RolUsuario.RESTAURANTE_ADMIN); 
                usuarioRepository.save(adminHornero);

                Restaurante hornero = new Restaurante(); 
                hornero.setNombre("El Hornero"); 
                hornero.setDireccion("Av. Paseo de la República 6500, Barranco"); 
                hornero.setHorarioAtencion("L-D 12pm - 10pm"); 
                hornero.setLatitud(-12.129); 
                hornero.setLongitud(-77.022); 
                hornero.setAdmin(adminHornero); 
                restauranteRepository.save(hornero);

                // Platos Hornero
                com.utec.foodapp.model.Plato p1 = new com.utec.foodapp.model.Plato();
                p1.setNombre("Pizza Personal 2x1");
                p1.setDescripcion("Promo 2x1 todos los lunes y jueves (mock)");
                p1.setPrecio(19.90);
                p1.setStockDisponible(20);
                p1.setRestaurante(hornero);
                platoRepository.save(p1);

                com.utec.foodapp.model.Plato p2 = new com.utec.foodapp.model.Plato();
                p2.setNombre("Pan al ajo");
                p2.setDescripcion("Pan al ajo recién horneado");
                p2.setPrecio(8.00);
                p2.setStockDisponible(40);
                p2.setRestaurante(hornero);
                platoRepository.save(p2);

                // ---- Mock: Otto Grill ----
                Usuario adminOtto = new Usuario(); 
                adminOtto.setEmail("admin.otto@utec.edu.pe"); 
                adminOtto.setPassword("admin"); 
                adminOtto.setRol(RolUsuario.RESTAURANTE_ADMIN); 
                usuarioRepository.save(adminOtto);

                Restaurante otto = new Restaurante(); 
                otto.setNombre("Otto Grill"); 
                otto.setDireccion("Av. UTEC 555, Barranco"); 
                otto.setHorarioAtencion("L-D 11am - 9pm"); 
                otto.setLatitud(-12.129); 
                otto.setLongitud(-77.022); 
                otto.setAdmin(adminOtto); 
                restauranteRepository.save(otto);

                com.utec.foodapp.model.Plato p3 = new com.utec.foodapp.model.Plato();
                p3.setNombre("Combo Burger + Papas");
                p3.setDescripcion("Hamburguesa clásica con papas y bebida (mock)");
                p3.setPrecio(24.50);
                p3.setStockDisponible(25);
                p3.setRestaurante(otto);
                platoRepository.save(p3);

                // ---- Mock: Supermarket UTEC ----
                Usuario adminSuper = new Usuario(); 
                adminSuper.setEmail("admin.supermarket@utec.edu.pe"); 
                adminSuper.setPassword("admin"); 
                adminSuper.setRol(RolUsuario.RESTAURANTE_ADMIN); 
                usuarioRepository.save(adminSuper);

                Restaurante market = new Restaurante(); 
                market.setNombre("Supermarket UTEC"); 
                market.setDireccion("Av. UTEC 777, Barranco"); 
                market.setHorarioAtencion("L-D 8am - 10pm"); 
                market.setLatitud(-12.129); 
                market.setLongitud(-77.022); 
                market.setAdmin(adminSuper); 
                market.setTipo(com.utec.foodapp.model.TipoRestaurante.RESTAURANTE);
                restauranteRepository.save(market);

                com.utec.foodapp.model.Plato m1 = new com.utec.foodapp.model.Plato();
                m1.setNombre("Pizza congelada");
                m1.setDescripcion("Pizza congelada lista para hornear (mock)");
                m1.setPrecio(15.90);
                m1.setStockDisponible(30);
                m1.setRestaurante(market);
                platoRepository.save(m1);

                com.utec.foodapp.model.Plato m2 = new com.utec.foodapp.model.Plato();
                m2.setNombre("Gaseosa 3L");
                m2.setDescripcion("Gaseosa de 3 litros, varias marcas");
                m2.setPrecio(12.00);
                m2.setStockDisponible(50);
                m2.setRestaurante(market);
                platoRepository.save(m2);
                System.out.println("¡Usuarios de prueba y restaurante inicial creados con éxito!"); 
            }
            // Seed adicionales: Minimarkets y nuevos restaurantes si faltan
            if (restauranteRepository.findByNombreContainingIgnoreCase("Tambo").isEmpty()) {
                Usuario adminTambo = usuarioRepository.findByEmail("admin.tambo@utec.edu.pe").orElseGet(() -> {
                    Usuario u = new Usuario();
                    u.setEmail("admin.tambo@utec.edu.pe");
                    u.setPassword("tambo123");
                    u.setRol(RolUsuario.RESTAURANTE_ADMIN);
                    return usuarioRepository.save(u);
                });

                Restaurante tambo = new Restaurante(); 
                tambo.setNombre("Tambo"); 
                tambo.setDireccion("Av. Almte. Miguel Grau 1604, Barranco"); 
                tambo.setHorarioAtencion("L-D 7am - 10pm"); 
                tambo.setLatitud(-12.135859720902571); 
                tambo.setLongitud(-77.02257849723235); 
                tambo.setAdmin(adminTambo); 
                tambo.setTipo(com.utec.foodapp.model.TipoRestaurante.MINIMARKET);
                restauranteRepository.save(tambo);

                com.utec.foodapp.model.Plato t1 = new com.utec.foodapp.model.Plato();
                t1.setNombre("Sándwich Triple");
                t1.setDescripcion("Clásico triple de pan de molde");
                t1.setPrecio(9.50);
                t1.setStockDisponible(40);
                t1.setRestaurante(tambo);
                platoRepository.save(t1);

                com.utec.foodapp.model.Plato t2 = new com.utec.foodapp.model.Plato();
                t2.setNombre("Bebida 500ml");
                t2.setDescripcion("Variedad de bebidas frías");
                t2.setPrecio(4.50);
                t2.setStockDisponible(100);
                t2.setRestaurante(tambo);
                platoRepository.save(t2);
            }

            if (restauranteRepository.findByNombreContainingIgnoreCase("Oxxo").isEmpty()) {
                Usuario adminOxxo = usuarioRepository.findByEmail("admin.oxxo@utec.edu.pe").orElseGet(() -> {
                    Usuario u = new Usuario();
                    u.setEmail("admin.oxxo@utec.edu.pe");
                    u.setPassword("oxxo123");
                    u.setRol(RolUsuario.RESTAURANTE_ADMIN);
                    return usuarioRepository.save(u);
                });

                Restaurante oxxo = new Restaurante();
                oxxo.setNombre("Oxxo");
                oxxo.setDireccion("Av. Grau 1200, Barranco");
                oxxo.setHorarioAtencion("L-D 24h");
                oxxo.setLatitud(-12.133);
                oxxo.setLongitud(-77.021);
                oxxo.setAdmin(adminOxxo);
                oxxo.setTipo(com.utec.foodapp.model.TipoRestaurante.MINIMARKET);
                restauranteRepository.save(oxxo);

                com.utec.foodapp.model.Plato o1 = new com.utec.foodapp.model.Plato();
                o1.setNombre("Hot Dog Clásico");
                o1.setDescripcion("Pan con salchicha y toppings");
                o1.setPrecio(7.00);
                o1.setStockDisponible(60);
                o1.setRestaurante(oxxo);
                platoRepository.save(o1);

                com.utec.foodapp.model.Plato o2 = new com.utec.foodapp.model.Plato();
                o2.setNombre("Café Americano");
                o2.setDescripcion("Café caliente mediano");
                o2.setPrecio(5.00);
                o2.setStockDisponible(80);
                o2.setRestaurante(oxxo);
                platoRepository.save(o2);
            }

            if (restauranteRepository.findByNombreContainingIgnoreCase("Don Mario").isEmpty()) {
                Usuario adminDon = usuarioRepository.findByEmail("admin.donmario@utec.edu.pe").orElseGet(() -> {
                    Usuario u = new Usuario();
                    u.setEmail("admin.donmario@utec.edu.pe");
                    u.setPassword("donmario123");
                    u.setRol(RolUsuario.RESTAURANTE_ADMIN);
                    return usuarioRepository.save(u);
                });

                Restaurante donMario = new Restaurante();
                donMario.setNombre("Don Mario");
                donMario.setDireccion("Av. San Martín 789, Barranco");
                donMario.setHorarioAtencion("L-D 11am - 10pm");
                donMario.setLatitud(-12.130);
                donMario.setLongitud(-77.020);
                donMario.setAdmin(adminDon);
                donMario.setTipo(com.utec.foodapp.model.TipoRestaurante.RESTAURANTE);
                restauranteRepository.save(donMario);

                com.utec.foodapp.model.Plato d1 = new com.utec.foodapp.model.Plato();
                d1.setNombre("Pizza Margarita");
                d1.setDescripcion("Clásica pizza margherita");
                d1.setPrecio(22.00);
                d1.setStockDisponible(25);
                d1.setRestaurante(donMario);
                platoRepository.save(d1);

                com.utec.foodapp.model.Plato d2 = new com.utec.foodapp.model.Plato();
                d2.setNombre("Ensalada mixta");
                d2.setDescripcion("Lechuga, tomate, cebolla y vinagreta");
                d2.setPrecio(12.00);
                d2.setStockDisponible(40);
                d2.setRestaurante(donMario);
                platoRepository.save(d2);
            }

            if (restauranteRepository.findByNombreContainingIgnoreCase("Piatto").isEmpty()) {
                Usuario adminPiatto = usuarioRepository.findByEmail("admin.piatto@utec.edu.pe").orElseGet(() -> {
                    Usuario u = new Usuario();
                    u.setEmail("admin.piatto@utec.edu.pe");
                    u.setPassword("piatto123");
                    u.setRol(RolUsuario.RESTAURANTE_ADMIN);
                    return usuarioRepository.save(u);
                });

                Restaurante piatto = new Restaurante(); 
                piatto.setNombre("Piatto"); 
                piatto.setDireccion("Av. UTEC 404, Barranco"); 
                piatto.setHorarioAtencion("L-D 12pm - 11pm"); 
                piatto.setLatitud(-12.129); 
                piatto.setLongitud(-77.022); 
                piatto.setAdmin(adminPiatto); 
                piatto.setTipo(com.utec.foodapp.model.TipoRestaurante.RESTAURANTE);
                restauranteRepository.save(piatto);

                com.utec.foodapp.model.Plato pt1 = new com.utec.foodapp.model.Plato();
                pt1.setNombre("Pasta Alfredo");
                pt1.setDescripcion("Fettuccine con salsa Alfredo");
                pt1.setPrecio(26.00);
                pt1.setStockDisponible(30);
                pt1.setRestaurante(piatto);
                platoRepository.save(pt1);
            }

            System.out.println("Seed adicionales: Tambo, Oxxo, Don Mario y Piatto verificados/creados.");

            // Añadir menú de almuerzos de prueba a todos los restaurantes si tienen pocos platos
            for (Restaurante r : restauranteRepository.findAll()) {
                java.util.List<com.utec.foodapp.model.Plato> actuales = platoRepository.findByRestauranteId(r.getId());
                java.util.Set<String> nombres = actuales.stream()
                        .map(com.utec.foodapp.model.Plato::getNombre)
                        .collect(java.util.stream.Collectors.toSet());

                // Catálogo básico de almuerzos (se agregan platos clásicos que teníamos antes)
                java.util.List<java.util.Map<String, Object>> almuerzos = java.util.List.of(
                        java.util.Map.of("n","Arroz con Pollo","d","Arroz con pollo y ensalada","p",14.00,"s",25),
                        java.util.Map.of("n","Ají de Gallina","d","Ají de gallina con papa y arroz","p",16.00,"s",25),
                        java.util.Map.of("n","Chaufa de Pollo","d","Arroz chaufa clásico","p",15.00,"s",30),
                        java.util.Map.of("n","Ceviche Clásico","d","Ceviche de pescado con camote y cancha","p",25.00,"s",20),
                        java.util.Map.of("n","Lentejas con Seco","d","Lentejas con seco de res","p",14.50,"s",20),
                        java.util.Map.of("n","Pollo a la Brasa 1/4","d","Con papas y ensalada","p",22.00,"s",30),
                        // Restaurados
                        java.util.Map.of("n","Seco de carne con frejoles","d","Seco de carne con frejoles y arroz","p",12.00,"s",30),
                        java.util.Map.of("n","Estofado de pollo","d","Estofado de pollo con arroz y papa","p",12.00,"s",30),
                        java.util.Map.of("n","Papa a la Huancaína","d","Entrada tradicional peruana","p",8.00,"s",40)
                );

                for (java.util.Map<String,Object> item : almuerzos) {
                    String nombre = (String)item.get("n");
                    if (!nombres.contains(nombre)) {
                        com.utec.foodapp.model.Plato pl = new com.utec.foodapp.model.Plato();
                        pl.setNombre(nombre);
                        pl.setDescripcion((String)item.get("d"));
                        pl.setPrecio((Double)item.get("p"));
                        pl.setStockDisponible((Integer)item.get("s"));
                        pl.setRestaurante(r);
                        platoRepository.save(pl);
                    }
                }
                // fin catálogo básico
            }

            // Asignar categorías a platos del restaurante Piatto
            for (Restaurante r : restauranteRepository.findByNombreContainingIgnoreCase("Piatto")) {
                java.util.List<com.utec.foodapp.model.Plato> platos = platoRepository.findByRestauranteId(r.getId());
                for (com.utec.foodapp.model.Plato pl : platos) {
                    String n = pl.getNombre();
                    if ("Lentejas con Seco".equalsIgnoreCase(n)) {
                        pl.setCategoria(com.utec.foodapp.model.CategoriaPlato.ECONOMICO);
                    } else if ("Arroz con Pollo".equalsIgnoreCase(n)) {
                        pl.setCategoria(com.utec.foodapp.model.CategoriaPlato.ESTUDIANTIL_1);
                    } else if ("Chaufa de Pollo".equalsIgnoreCase(n)) {
                        pl.setCategoria(com.utec.foodapp.model.CategoriaPlato.ESTUDIANTIL_2);
                    } else if ("Pollo a la Brasa 1/4".equalsIgnoreCase(n)) {
                        pl.setCategoria(com.utec.foodapp.model.CategoriaPlato.EJECUTIVO);
                    } else if ("Ceviche Clásico".equalsIgnoreCase(n)) {
                        pl.setCategoria(com.utec.foodapp.model.CategoriaPlato.SALUDABLE);
                    } else if ("Seco de carne con frejoles".equalsIgnoreCase(n)) {
                        pl.setCategoria(com.utec.foodapp.model.CategoriaPlato.ESTUDIANTIL_1);
                    } else if ("Estofado de pollo".equalsIgnoreCase(n)) {
                        pl.setCategoria(com.utec.foodapp.model.CategoriaPlato.ESTUDIANTIL_1);
                    } else if ("Papa a la Huancaína".equalsIgnoreCase(n)) {
                        pl.setCategoria(com.utec.foodapp.model.CategoriaPlato.ECONOMICO);
                    } else if ("Pasta Alfredo".equalsIgnoreCase(n)) {
                        pl.setCategoria(com.utec.foodapp.model.CategoriaPlato.ESTUDIANTIL_2);
                    }
                    platoRepository.save(pl);
                }
            }

            // NUEVO: Asignar categorías mock a todos los restaurantes (excepto Piatto)
            for (Restaurante r : restauranteRepository.findAll()) {
                String rn = r.getNombre() != null ? r.getNombre().toLowerCase() : "";
                if (rn.contains("piatto")) continue; // respetar data real de Piatto
                java.util.List<com.utec.foodapp.model.Plato> platosResto = platoRepository.findByRestauranteId(r.getId());
                for (com.utec.foodapp.model.Plato pl : platosResto) {
                    String nombre = pl.getNombre() != null ? pl.getNombre().toLowerCase() : "";
                    double precio = pl.getPrecio();
                    com.utec.foodapp.model.CategoriaPlato cat;

                    // Reglas por nombre
                    if (nombre.contains("ensalada") || nombre.contains("ceviche") || nombre.contains("fruta")) {
                        cat = com.utec.foodapp.model.CategoriaPlato.SALUDABLE;
                    } else if (nombre.contains("lentejas") || nombre.contains("sopa") || nombre.contains("café") || nombre.contains("bebida") || nombre.contains("sandwich") || nombre.contains("sándwich")) {
                        cat = com.utec.foodapp.model.CategoriaPlato.ECONOMICO;
                    } else if (nombre.contains("arroz con pollo")) {
                        cat = com.utec.foodapp.model.CategoriaPlato.ESTUDIANTIL_1;
                    } else if (nombre.contains("chaufa")) {
                        cat = com.utec.foodapp.model.CategoriaPlato.ESTUDIANTIL_2;
                    } else if (nombre.contains("pollo a la brasa") || nombre.contains("pizza") || nombre.contains("combo")) {
                        cat = com.utec.foodapp.model.CategoriaPlato.EJECUTIVO;
                    } else {
                        // Fallback por precio inspirado en rangos UTEC
                        if (precio <= 11.5) {
                            cat = com.utec.foodapp.model.CategoriaPlato.ECONOMICO;
                        } else if (precio <= 14.5) {
                            cat = com.utec.foodapp.model.CategoriaPlato.ESTUDIANTIL_1;
                        } else if (precio <= 16.5) {
                            cat = com.utec.foodapp.model.CategoriaPlato.ESTUDIANTIL_2;
                        } else if (precio <= 18.0) {
                            cat = com.utec.foodapp.model.CategoriaPlato.EJECUTIVO;
                        } else {
                            cat = com.utec.foodapp.model.CategoriaPlato.SALUDABLE; // o premium
                        }
                    }
                    pl.setCategoria(cat);
                    try { platoRepository.save(pl); } catch (Exception ignored) {}
                }
            }

            // Actualizar todos los precios de Don Mario a S/ 12.00
            for (Restaurante r : restauranteRepository.findByNombreContainingIgnoreCase("Don Mario")) {
                java.util.List<com.utec.foodapp.model.Plato> platos = platoRepository.findByRestauranteId(r.getId());
                for (com.utec.foodapp.model.Plato pl : platos) {
                    if (pl.getPrecio() != 12.00) {
                        pl.setPrecio(12.00);
                        platoRepository.save(pl);
                    }
                }
            }

            // Rotar emails y contraseñas de todos los admins de restaurantes
            for (Restaurante r : restauranteRepository.findAll()) {
                com.utec.foodapp.model.Usuario admin = r.getAdmin();
                if (admin != null && admin.getRol() == com.utec.foodapp.model.RolUsuario.RESTAURANTE_ADMIN) {
                    String slug = r.getNombre().toLowerCase().replaceAll("[^a-z0-9]+","-").replaceAll("(^-|-$)","");
                    String newEmail = "admin." + slug + "@utecfoods.local";
                    if (!newEmail.equals(admin.getEmail())) {
                        java.util.Optional<com.utec.foodapp.model.Usuario> existing = usuarioRepository.findByEmail(newEmail);
                        if (existing.isEmpty() || existing.get().getId().equals(admin.getId())) {
                            admin.setEmail(newEmail);
                        } else {
                            System.out.println("[Seed] Email ya en uso para " + r.getNombre() + ": " + newEmail + ", se omite cambio.");
                        }
                    }
                    admin.setPassword("admin-" + slug + "-2025");
                    usuarioRepository.save(admin);
                }
            }

            // Forzar override total del admin de TAMBO a Gmail para pruebas
            for (Restaurante r : restauranteRepository.findByNombreContainingIgnoreCase("Tambo")) {
                com.utec.foodapp.model.Usuario admin = r.getAdmin();
                if (admin != null) {
                    String gmail = "luisfelipe.28h@gmail.com";
                    if (!gmail.equalsIgnoreCase(admin.getEmail())) {
                        java.util.Optional<com.utec.foodapp.model.Usuario> exists = usuarioRepository.findByEmail(gmail);
                        if (exists.isEmpty() || exists.get().getId().equals(admin.getId())) {
                            admin.setEmail(gmail);
                            usuarioRepository.save(admin);
                            System.out.println("[Seed] Admin TAMBO forzado a " + gmail);
                        } else {
                            System.out.println("[Seed] No se puede forzar TAMBO a Gmail: ya existe otro usuario con ese correo.");
                        }
                    }
                }
            }

            // Limpieza: marcar pedidos antiguos del alumno como entregados o cancelados y restaurar stock
            usuarioRepository.findByEmail("alumno@utec.edu.pe").ifPresent(u -> {
                java.util.List<com.utec.foodapp.model.Pedido> pedidos = pedidoRepository.findByUsuario(u);
                java.time.LocalDateTime ahora = java.time.LocalDateTime.now();
                for (com.utec.foodapp.model.Pedido p : pedidos) {
                    if (p.getFechaCreacion() != null && p.getFechaCreacion().isBefore(ahora.minusHours(1))) {
                        if (p.getEstado() == com.utec.foodapp.model.EstadoPedido.CONFIRMADO) {
                            try {
                                p.setEstado(com.utec.foodapp.model.EstadoPedido.ENTREGADO);
                                pedidoRepository.save(p);
                                System.out.println("[Seed limpieza] Pedido " + p.getId() + " marcado como ENTREGADO.");
                            } catch (Exception e) {
                                // Fallback si la BD tiene constraint que no permite ENTREGADO
                                System.out.println("[Seed limpieza][WARN] No se pudo marcar ENTREGADO para pedido " + p.getId() + ": " + e.getMessage());
                                p.setEstado(com.utec.foodapp.model.EstadoPedido.CONFIRMADO);
                                try { pedidoRepository.save(p); } catch (Exception ignored) {}
                            }
                        } else if (p.getEstado() == com.utec.foodapp.model.EstadoPedido.PENDIENTE) {
                            // Restaurar stock de los items
                            java.util.List<com.utec.foodapp.model.PedidoItem> items = pedidoItemRepository.findByPedido(p);
                            for (com.utec.foodapp.model.PedidoItem it : items) {
                                com.utec.foodapp.model.Plato plato = it.getPlato();
                                plato.setStockDisponible(plato.getStockDisponible() + it.getCantidad());
                                try { platoRepository.save(plato); } catch (Exception ignored) {}
                            }
                            try {
                                p.setEstado(com.utec.foodapp.model.EstadoPedido.CANCELADO);
                                pedidoRepository.save(p);
                                System.out.println("[Seed limpieza] Pedido " + p.getId() + " cancelado y stock restaurado.");
                            } catch (Exception e) {
                                // Fallback si la BD no permite CANCELADO
                                System.out.println("[Seed limpieza][WARN] No se pudo cancelar pedido " + p.getId() + ": " + e.getMessage());
                                p.setEstado(com.utec.foodapp.model.EstadoPedido.RECHAZADO);
                                try { pedidoRepository.save(p); } catch (Exception ignored) {}
                            }
                        }
                    }
                }
            });

        };
    }

    @Bean
    @Order(200)
    public CommandLineRunner encodePasswords(UsuarioRepository usuarioRepository,
                                             org.springframework.security.crypto.password.PasswordEncoder passwordEncoder) {
        return args -> {
            usuarioRepository.findAll().forEach(usuario -> {
                String pwd = usuario.getPassword();
                // Si la contraseña no está en formato BCrypt, la codificamos
                if (pwd != null && !pwd.startsWith("$2a$") && !pwd.startsWith("$2b$") && !pwd.startsWith("$2y$")) {
                    usuario.setPassword(passwordEncoder.encode(pwd));
                    usuarioRepository.save(usuario);
                }
            });
        };
    }

    // DEBUG: Imprime el estado de las contraseñas al iniciar (para validar login)
    @Bean
    @Order(300)
    public CommandLineRunner debugPrintPasswords(UsuarioRepository usuarioRepository) {
        return args -> {
            System.out.println("[DEBUG pwd] Estado de contraseñas al iniciar:");
            usuarioRepository.findAll().forEach(u -> {
                String pwd = u.getPassword();
                boolean isBCrypt = pwd != null && (pwd.startsWith("$2a$") || pwd.startsWith("$2b$") || pwd.startsWith("$2y$"));
                String preview = (pwd != null && pwd.length() > 12) ? pwd.substring(0, 12) + "..." : (pwd == null ? "null" : pwd);
                System.out.println(" - " + u.getEmail() + " | rol=" + u.getRol() + " | bcrypt=" + isBCrypt + " | pwd=" + preview);
            });
        };
    }
}