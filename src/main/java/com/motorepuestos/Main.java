package com.motorepuestos;

import org.springframework.context.annotation.Profile;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Scanner;

@Component
@Profile("cli")
public class Main implements CommandLineRunner {

    private final ProductoService service;
    private final Scanner sc = new Scanner(System.in);

    public Main(ProductoService service) {
        this.service = service;
    }

    @Override
    public void run(String... args) {
        linea2();
        System.out.println("          🔧  MOTO REPUESTOS  —  Sistema de Inventario (CLI)");
        linea2();
        menu();
    }

    // ─── utilidades de formato ────────────────────────────────────────────────

    static String rep(char c, int n) { StringBuilder sb = new StringBuilder(n); for (int i = 0; i < n; i++) sb.append(c); return sb.toString(); }
    static void linea()  { System.out.println(rep('-', 72)); }
    static void linea2() { System.out.println(rep('=', 72)); }

    static String col(String s, int w) {
        if (s == null) s = "-";
        return s.length() > w ? s.substring(0, w - 1) + "…" : String.format("%-" + w + "s", s);
    }

    // ─── menú ─────────────────────────────────────────────────────────────────

    void menu() {
        while (true) {
            linea();
            System.out.println("  MENÚ PRINCIPAL");
            linea();
            System.out.println("  [1] Listar productos");
            System.out.println("  [2] Buscar producto");
            System.out.println("  [3] Agregar producto");
            System.out.println("  [4] Actualizar producto");
            System.out.println("  [5] Eliminar producto");
            System.out.println("  [6] Salir");
            linea();
            System.out.print("  Opción: ");

            String op = sc.nextLine().trim();
            System.out.println();

            if      (op.equals("1")) listar();
            else if (op.equals("2")) buscar();
            else if (op.equals("3")) agregar();
            else if (op.equals("4")) actualizar();
            else if (op.equals("5")) eliminar();
            else if (op.equals("6")) { System.out.println("  Hasta luego!\n"); return; }
            else System.out.println("  Opcion invalida");
        }
    }

    // ─── listar ───────────────────────────────────────────────────────────────

    void listar() {
        try {
            List<Producto> productos = service.listar(null);
            encabezadoTabla();
            for (Producto producto : productos) {
                filaProducto(producto);
            }
            linea();
            System.out.printf("  Total: %d producto(s)%n", productos.size());
        } catch (Exception e) {
            System.out.println("  ✘ Error: " + e.getMessage());
        }
    }

    // ─── buscar ───────────────────────────────────────────────────────────────

    void buscar() {
        System.out.print("  Buscar (código/nombre/marca): ");
        String texto = sc.nextLine().trim();
        if (texto.isEmpty()) return;

        try {
            List<Producto> productos = service.listar(texto);
            encabezadoTabla();
            int n = 0;
            for (Producto producto : productos) {
                filaProducto(producto);
                n++;
            }
            linea();
            System.out.printf("  %d resultado(s) para \"%s\"%n", n, texto);
        } catch (Exception e) {
            System.out.println("  ✘ Error: " + e.getMessage());
        }
    }

    // ─── tabla helpers ────────────────────────────────────────────────────────

    static void encabezadoTabla() {
        linea();
        System.out.printf("  %-4s %-10s %-20s %-10s %-12s %8s %8s %6s%n",
                "ID", "CODIGO", "NOMBRE", "TIPO", "CATEGORIA", "COSTO", "VENTA", "STOCK");
        linea();
    }

    void filaProducto(Producto producto) {
        System.out.printf("  %-4d %-10s %-20s %-10s %-12s %8.2f %8.2f %6d%n",
                producto.getId(),
                col(producto.getCodigo(), 10),
                col(producto.getNombre(), 20),
                col(producto.getTipoVehiculo(), 10),
                col(producto.getCategoria(), 12),
                producto.getPrecioCosto() != null ? producto.getPrecioCosto() : 0.0,
                producto.getPrecioVenta() != null ? producto.getPrecioVenta() : 0.0,
                producto.getStock());
    }

    // ─── agregar ──────────────────────────────────────────────────────────────

    void agregar() {
        System.out.println("  ── NUEVO PRODUCTO ──");
        try {
            Producto producto = new Producto();
            System.out.print("  Código       : "); producto.setCodigo(sc.nextLine().trim());
            System.out.print("  Nombre       : "); producto.setNombre(sc.nextLine().trim());
            System.out.print("  Descripción  : "); producto.setDescripcion(sc.nextLine().trim());
            System.out.print("  Tipo (MOTO/BICICLETA): "); producto.setTipoVehiculo(sc.nextLine().trim().toUpperCase());
            System.out.print("  Categoría    : "); producto.setCategoria(sc.nextLine().trim());
            System.out.print("  Marca        : "); producto.setMarca(sc.nextLine().trim());
            System.out.print("  Modelo       : "); producto.setModelo(sc.nextLine().trim());
            System.out.print("  Año          : "); String anioStr = sc.nextLine().trim();
            System.out.print("  Proveedor    : "); producto.setProveedor(sc.nextLine().trim());
            System.out.print("  Precio costo : "); producto.setPrecioCosto(Double.parseDouble(sc.nextLine().trim()));
            System.out.print("  Precio venta : "); producto.setPrecioVenta(Double.parseDouble(sc.nextLine().trim()));
            System.out.print("  Stock inicial: "); producto.setStock(Integer.parseInt(sc.nextLine().trim()));

            if (!anioStr.isEmpty()) {
                producto.setAnio(Integer.parseInt(anioStr));
            }

            service.guardar(producto);
            System.out.println("\n  ✔ Producto guardado correctamente!");
        } catch (NumberFormatException e) {
            System.out.println("  ✘ Valor numérico inválido");
        } catch (Exception e) {
            System.out.println("  ✘ Error: " + e.getMessage());
        }
    }

    // ─── actualizar ───────────────────────────────────────────────────────────

    void actualizar() {
        try {
            System.out.print("  ID a editar: ");
            Integer id = Integer.parseInt(sc.nextLine().trim());
            Producto producto = service.obtenerPorId(id);
            if (producto == null) { System.out.println("  ✘ Producto no encontrado"); return; }

            System.out.println();
            System.out.printf("  Nombre actual  : %s%n", producto.getNombre());
            System.out.printf("  Precio costo   : %.2f%n", producto.getPrecioCosto() != null ? producto.getPrecioCosto() : 0.0);
            System.out.printf("  Precio venta   : %.2f%n", producto.getPrecioVenta() != null ? producto.getPrecioVenta() : 0.0);
            System.out.printf("  Stock actual   : %d%n", producto.getStock());
            System.out.println();

            System.out.print("  Nuevo precio venta (Enter para omitir): "); String sv = sc.nextLine().trim();
            System.out.print("  Nuevo stock        (Enter para omitir): "); String ss = sc.nextLine().trim();
            System.out.print("  Nuevo precio costo (Enter para omitir): "); String sc2 = sc.nextLine().trim();

            if (!sv.isEmpty()) producto.setPrecioVenta(Double.parseDouble(sv));
            if (!ss.isEmpty()) producto.setStock(Integer.parseInt(ss));
            if (!sc2.isEmpty()) producto.setPrecioCosto(Double.parseDouble(sc2));

            service.guardar(producto);
            System.out.println("  ✔ Producto actualizado!");
        } catch (NumberFormatException e) {
            System.out.println("  ✘ Valor numérico inválido");
        } catch (Exception e) {
            System.out.println("  ✘ Error: " + e.getMessage());
        }
    }

    // ─── eliminar ─────────────────────────────────────────────────────────────

    void eliminar() {
        try {
            System.out.print("  ID a eliminar: ");
            Integer id = Integer.parseInt(sc.nextLine().trim());
            Producto producto = service.obtenerPorId(id);
            if (producto == null) { System.out.println("  ✘ Producto no encontrado"); return; }

            System.out.printf("  ¿Eliminar \"%s\" (%s)? [s/N]: ", producto.getNombre(), producto.getCodigo());
            String conf = sc.nextLine().trim().toLowerCase();
            if (!conf.equals("s")) { System.out.println("  Cancelado."); return; }

            service.eliminar(id);
            System.out.println("  ✔ Producto eliminado!");
        } catch (NumberFormatException e) {
            System.out.println("  ✘ Valor numérico inválido");
        } catch (Exception e) {
            System.out.println("  ✘ Error: " + e.getMessage());
        }
    }
}
