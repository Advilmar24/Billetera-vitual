package com.banco.cartera.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Servicio encargado de gestionar el envío de notificaciones por correo electrónico.
 * Se conecta al servidor SMTP configurado (por ejemplo, Mailtrap en entornos de pruebas)
 * para despachar los códigos OTP de confirmación de pago.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    /**
     * Envía un correo electrónico al cliente con el código OTP de 6 dígitos requerido para autorizar un pago.
     *
     * @param destinatario Dirección de correo electrónico del cliente.
     * @param nombres      Nombre completo del cliente para personalizar el saludo.
     * @param token        Código numérico OTP de 6 dígitos autogenerado.
     * @throws RuntimeException si ocurre una falla técnica o error de conexión al servidor de correo SMTP.
     */
    public void enviarToken(String destinatario, String nombres, String token) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(destinatario);
            message.setSubject("Código de confirmación - Cartera Virtual");
            message.setText("""
                    Hola %s,

                    Tu código de confirmación para completar el pago es:

                    %s

                    Este código expira en 15 minutos.
                    Si no realizaste esta solicitud, ignora este mensaje.

                    Cartera Virtual
                    """.formatted(nombres, token));

            mailSender.send(message);
            log.info("Correo enviado exitosamente a: {}", destinatario);

        } catch (Exception ex) {
            log.error("Error al enviar correo a {}: {}", destinatario, ex.getMessage(), ex);
            throw new RuntimeException("No se pudo enviar el correo de confirmación");
        }
    }
}