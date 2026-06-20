package com.adventureworks.orders.controller;

import com.adventureworks.orders.dto.OrderHistoryResult;
import com.adventureworks.orders.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.nio.charset.StandardCharsets;

@Controller
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @PostMapping("/historial")
    public String verHistorial(@RequestParam("customerId") Integer customerId, Model model) {
        try {
            OrderHistoryResult resultado = orderService.getCustomerOrderHistory(customerId);
            model.addAttribute("resultado", resultado);
        } catch (Exception ex) {
            model.addAttribute("error", "Error al consultar el historial: " + ex.getMessage());
        }
        return "result";
    }

    @GetMapping("/descargar/{customerId}")
    public ResponseEntity<byte[]> descargar(@PathVariable Integer customerId) throws Exception {
        OrderHistoryResult resultado = orderService.getCustomerOrderHistory(customerId);

        StringBuilder sb = new StringBuilder();
        sb.append("HISTORIAL DE ORDENES - CLIENTE ID: ").append(customerId).append("\n");
        resultado.getOrders().forEach(o -> sb.append(String.format(
            "Orden #%d | Fecha: %s | Estado: %s | Total: %s\n",
            o.getSalesOrderId(),
            o.getOrderDate() != null ? o.getOrderDate().toLocalDate() : "-",
            o.getStatusDescription(),
            o.getTotalDue()
        )));
        sb.append("\nTotal gastado: ").append(resultado.getTotalSpent()).append("\n");
        if (resultado.getMaxOrder() != null) {
            sb.append("Orden mayor: #").append(resultado.getMaxOrder().getSalesOrderId())
              .append(" (").append(resultado.getMaxOrder().getTotalDue()).append(")\n");
        }

        byte[] contenido = sb.toString().getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=historial_cliente_" + customerId + ".txt")
            .header(HttpHeaders.CONTENT_TYPE, "text/plain; charset=UTF-8")
            .body(contenido);
    }
}
