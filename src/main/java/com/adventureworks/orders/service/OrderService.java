package com.adventureworks.orders.service;

import com.adventureworks.orders.dto.OrderHistoryResult;
import com.adventureworks.orders.model.SalesOrder;
import com.adventureworks.orders.repository.SalesOrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

@Service
public class OrderService {

    private static final DateTimeFormatter FECHA_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Autowired
    private SalesOrderRepository salesOrderRepository;

    public OrderHistoryResult getCustomerOrderHistory(Integer customerId) throws Exception {

        List<SalesOrder> ordenes = salesOrderRepository.findByCustomerId(customerId);

        if (ordenes.isEmpty()) {
            OrderHistoryResult vacio = new OrderHistoryResult();
            vacio.setCustomerId(customerId);
            vacio.setOrders(new ArrayList<>());
            vacio.setTotalSpent(BigDecimal.ZERO);
            return vacio;
        }

        // Collection: List ordenada por fecha descendente
        List<SalesOrder> ordenadas = new ArrayList<>(ordenes);
        ordenadas.sort(Comparator.comparing(SalesOrder::getOrderDate).reversed());

        // Threads: ExecutorService con 2 tareas en paralelo
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Callable<BigDecimal> tareaTotal = () -> {
                BigDecimal total = BigDecimal.ZERO;
                for (SalesOrder o : ordenadas) total = total.add(o.getTotalDue());
                return total;
            };

            Callable<SalesOrder> tareaMax = () -> {
                SalesOrder mayor = null;
                for (SalesOrder o : ordenadas) {
                    if (mayor == null || o.getTotalDue().compareTo(mayor.getTotalDue()) > 0) mayor = o;
                }
                return mayor;
            };

            Future<BigDecimal> futureTotal = executor.submit(tareaTotal);
            Future<SalesOrder> futureMax = executor.submit(tareaMax);

            BigDecimal totalGastado = futureTotal.get();
            SalesOrder ordenMayor = futureMax.get();

            // Java I/O: guardar historial en .txt
            String ruta = guardarHistorialEnArchivo(customerId, ordenadas, totalGastado, ordenMayor);

            OrderHistoryResult resultado = new OrderHistoryResult();
            resultado.setCustomerId(customerId);
            resultado.setOrders(ordenadas);
            resultado.setTotalSpent(totalGastado);
            resultado.setMaxOrder(ordenMayor);
            resultado.setFilePath(ruta);
            return resultado;
        } finally {
            executor.shutdown();
        }
    }

    private String guardarHistorialEnArchivo(Integer customerId, List<SalesOrder> ordenes,
                                             BigDecimal total, SalesOrder mayor) throws IOException {
        File carpeta = new File("output");
        if (!carpeta.exists()) carpeta.mkdirs();
        File archivo = new File(carpeta, "historial_cliente_" + customerId + ".txt");

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(archivo))) {
            writer.write("HISTORIAL DE ORDENES - CLIENTE ID: " + customerId);
            writer.newLine();
            for (SalesOrder o : ordenes) {
                writer.write(String.format("Orden #%d | Fecha: %s | Estado: %s | Total: %s",
                        o.getSalesOrderId(),
                        o.getOrderDate() != null ? o.getOrderDate().format(FECHA_FMT) : "-",
                        o.getStatusDescription(), o.getTotalDue()));
                writer.newLine();
            }
            writer.newLine();
            writer.write("Total gastado por el cliente: " + total);
            writer.newLine();
            if (mayor != null) {
                writer.write("Orden con mayor importe: #" + mayor.getSalesOrderId() + " (" + mayor.getTotalDue() + ")");
                writer.newLine();
            }
        }
        return archivo.getAbsolutePath();
    }
}