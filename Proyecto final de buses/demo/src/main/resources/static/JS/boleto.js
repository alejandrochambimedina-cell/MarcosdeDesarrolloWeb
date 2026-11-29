/* ===== BOLETO - JAVASCRIPT =====
   Paso final del flujo: Servicios -> Buses -> Reserva -> BOLETO.
   Esta página tiene 3 estados:
     1. Sin reserva en curso   -> invita a empezar por Servicios.
     2. Reserva sin boleto     -> pide los datos del pasajero.
     3. Boleto emitido         -> muestra el resumen y el boleto. */

/* ========== LEER LO GUARDADO ================ */

function leer(clave) {
    return JSON.parse(localStorage.getItem(clave) || "null");
}

const servicio = leer("servicioSeleccionado");
const viaje = leer("reservaBus");
const asientos = leer("asientosSeleccionados");
const equipaje = leer("equipajeSeleccionado");
const boletoEmitido = leer("boletoEmitido");

let tokenJwt = null;


async function obtenerTokenJwt() {
    if (tokenJwt) return tokenJwt;

    const csrfToken = document.querySelector(
        'meta[name="_csrf"]'
    )?.content;

    const csrfHeader = document.querySelector(
        'meta[name="_csrf_header"]'
    )?.content;

    if (!csrfToken || !csrfHeader) {
        throw new Error("No se encontró el token CSRF de la sesión.");
    }

    const respuesta = await fetch("/sesion/token", {
        method: "POST",
        headers: {
            [csrfHeader]: csrfToken
        },
        credentials: "same-origin"
    });

    if (respuesta.status === 401) {
        window.location.href = "/login";
        throw new Error("Tu sesión ha expirado. Inicia sesión nuevamente.");
    }

    if (!respuesta.ok) {
        throw new Error("No se pudo obtener la autorización. HTTP " + respuesta.status);
    }

    const datos = await respuesta.json();
    tokenJwt = datos.token;

    if (!tokenJwt) {
        throw new Error("El servidor no devolvió un token válido.");
    }

    return tokenJwt;
}

/* ========== CONTROL DE ESTADOS ================ */

const faseVacia = document.getElementById("faseVacia");
const faseDatos = document.getElementById("faseDatos");
const faseBoleto = document.getElementById("faseBoleto");

function mostrarFase(fase) {
    if (faseVacia) faseVacia.hidden = fase !== faseVacia;
    if (faseDatos) faseDatos.hidden = fase !== faseDatos;
    if (faseBoleto) faseBoleto.hidden = fase !== faseBoleto;
}

const hayReserva = servicio && viaje && asientos &&
    asientos.length > 0 && equipaje;

/* ========== TEXTOS Y CÁLCULOS AUXILIARES ================ */

function texto(id, valor) {
    document.getElementById(id).textContent = valor;
}

function descripcionEquipaje(maletas) {
    if (maletas === 0) return "Solo equipaje de mano";

    return "Equipaje de mano + " + maletas +
        (maletas === 1 ? " maleta" : " maletas");
}

function calcularTotales() {
    const precioAsientos = servicio.precio * asientos.length;

    return {
        precioAsientos: precioAsientos,
        precioEquipaje: equipaje.precio,
        total: precioAsientos + equipaje.precio
    };
}

/* ========== PINTAR EL BOLETO ================ */

function pintarBoleto(boleto) {
    const nombreCompleto =
        boleto.pasajero.nombres + " " + boleto.pasajero.apellidos;

    const listaAsientos = boleto.asientos.join(", ");

    texto("resumenRuta", boleto.ruta);
    texto("resumenFecha", boleto.fecha);
    texto("resumenBus", boleto.bus);
    texto("resumenPasajero", nombreCompleto);
    texto("resumenSalida", boleto.salida);
    texto("resumenLlegada", boleto.llegada);
    texto("resumenServicio", boleto.servicio);
    texto("resumenAsiento", listaAsientos);
    texto("resumenEquipaje", descripcionEquipaje(boleto.maletas));

    texto(
        "etiquetaPasaje",
        "Pasaje (" + boleto.asientos.length +
        (boleto.asientos.length === 1 ? " asiento" : " asientos") +
        " × S/. " + boleto.precioAsiento + ")"
    );

    texto("precioPasaje",
        "S/. " + (boleto.precioAsiento * boleto.asientos.length));
    texto("precioEquipaje", "S/. " + boleto.precioEquipaje);
    texto("precioTotal", "S/. " + boleto.total);

    texto("ticketBus", boleto.bus.toUpperCase());
    texto("ticketRuta", boleto.ruta);
    texto("ticketFecha", boleto.fecha);
    texto("ticketSalida", boleto.salida);
    texto("ticketLlegada", boleto.llegada);
    texto("ticketPasajero", nombreCompleto);
    texto("ticketDni", boleto.pasajero.dni);
    texto("ticketAsiento", listaAsientos);
    texto("ticketServicio", boleto.servicio);
    texto("ticketCodigo", boleto.codigo);
}

/* ===== RECUPERAR RESERVAS GUARDADAS EN H2 ===== */

async function cargarReservasGuardadas() {
    try {
        const token = await obtenerTokenJwt();

        const respuesta = await fetch("/api/reservas", {
            method: "GET",
            headers: {
                "Authorization": "Bearer " + token
            },
            credentials: "same-origin"
        });

        if (respuesta.status === 401) {
            tokenJwt = null;
            window.location.href = "/login";
            return;
        }

        if (!respuesta.ok) {
            throw new Error("No se pudieron cargar tus reservas.");
        }

        const reservas = await respuesta.json();

        if (!Array.isArray(reservas) || reservas.length === 0) {
            mostrarFase(faseVacia);
            return;
        }

        const reserva = reservas[0];

        const boleto = {
            id: reserva.id,
            codigo: reserva.codigo,
            ruta: reserva.ruta,
            fecha: reserva.fechaViaje,
            bus: reserva.bus,
            salida: reserva.horaSalida,
            llegada: reserva.horaLlegada,
            servicio: reserva.servicio,
            asientos: String(reserva.asientos || "")
                .split(",")
                .map(asiento => asiento.trim())
                .filter(Boolean),
            maletas: reserva.maletas,
            total: Number(reserva.total),
            pasajero: {
                nombres: reserva.nombresPasajero,
                apellidos: reserva.apellidosPasajero,
                dni: reserva.dniPasajero,
                telefono: reserva.telefonoPasajero,
                correo: reserva.correoPasajero
            }
        };

        pintarBoleto(boleto);
        mostrarFase(faseBoleto);

    } catch (error) {
        console.error("Error al recuperar reservas:", error);
        alert("No se pudieron cargar tus reservas: " + error.message);
    }
}

/* ========== FORMULARIO DEL PASAJERO ================ */

function prepararFormulario() {
    const totales = calcularTotales();

    texto("datosRuta", viaje.ruta);
    texto("datosFecha", viaje.fecha);
    texto("datosBus", viaje.bus + " (" +
        viaje.salida + " - " + viaje.llegada + ")");
    texto("datosServicio", servicio.nombre);
    texto("datosAsientos", asientos.join(", "));
    texto("datosTotal", "S/. " + totales.total);

    const formPasajero = document.getElementById("formPasajero");

    document.getElementById("dni").addEventListener("input", function () {
        this.value = this.value.replace(/\D/g, "").slice(0, 8);
    });

    document.getElementById("telefono").addEventListener("input", function () {
        this.value = this.value.replace(/\D/g, "").slice(0, 9);
    });

    const guardados = leer("datosPasajero");

    if (guardados) {
        document.getElementById("nombres").value =
            guardados.nombres || document.getElementById("nombres").value;
        document.getElementById("apellidos").value =
            guardados.apellidos || document.getElementById("apellidos").value;
        document.getElementById("dni").value = guardados.dni || "";
        document.getElementById("fechaNacimiento").value =
            guardados.fechaNacimiento || "";
        document.getElementById("sexo").value = guardados.sexo || "";
        document.getElementById("telefono").value = guardados.telefono || "";
        document.getElementById("correo").value =
            guardados.correo || document.getElementById("correo").value;
        document.getElementById("emergencia").value =
            guardados.contactoEmergencia || "";
    }

    formPasajero.addEventListener("submit", async function (evento) {
        evento.preventDefault();

        if (!formPasajero.checkValidity()) {
            formPasajero.classList.add("was-validated");
            return;
        }

        const pasajero = {
            nombres: document.getElementById("nombres").value.trim(),
            apellidos: document.getElementById("apellidos").value.trim(),
            dni: document.getElementById("dni").value.trim(),
            fechaNacimiento:
                document.getElementById("fechaNacimiento").value,
            sexo: document.getElementById("sexo").value,
            telefono: document.getElementById("telefono").value.trim(),
            correo: document.getElementById("correo").value.trim(),
            contactoEmergencia:
                document.getElementById("emergencia").value.trim()
        };

        const botonConfirmar = formPasajero.querySelector(
            'button[type="submit"]'
        );

        if (botonConfirmar) botonConfirmar.disabled = true;

        try {
            const token = await obtenerTokenJwt();

            const respuesta = await fetch("/api/reservas", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": "Bearer " + token
                },
                credentials: "same-origin",
                body: JSON.stringify({
                    ruta: viaje.ruta,
                    fecha: viaje.fechaISO,
                    bus: viaje.bus,
                    salida: viaje.salida,
                    llegada: viaje.llegada,
                    servicio: servicio.nombre,
                    asientos: asientos,
                    maletas: equipaje.maletas,
                    total: totales.total,
                    pasajero: pasajero
                })
            });

            if (!respuesta.ok) {
                const mensaje = await respuesta.text();

                if (respuesta.status === 401) {
                    tokenJwt = null;
                }

                throw new Error(
                    mensaje || "No se pudo guardar la reserva."
                );
            }

            const resultado = await respuesta.json();

            const boleto = {
                codigo: resultado.codigo,
                id: resultado.id,
                ruta: viaje.ruta,
                fecha: viaje.fechaISO,
                bus: viaje.bus,
                salida: viaje.salida,
                llegada: viaje.llegada,
                servicio: servicio.nombre,
                precioAsiento: servicio.precio,
                asientos: asientos,
                maletas: equipaje.maletas,
                precioEquipaje: totales.precioEquipaje,
                total: totales.total,
                pasajero: pasajero
            };

            localStorage.setItem("datosPasajero", JSON.stringify(pasajero));
            localStorage.setItem("boletoEmitido", JSON.stringify(boleto));

            pintarBoleto(boleto);
            mostrarFase(faseBoleto);
            window.scrollTo({ top: 0, behavior: "smooth" });

        } catch (error) {
            alert("No se pudo guardar la reserva: " + error.message);
        } finally {
            if (botonConfirmar) botonConfirmar.disabled = false;
        }
    });
}

/* ========== DECIDIR QUÉ ESTADO MOSTRAR ================ */

function inicializarBoleto() {
    const boletoGuardado = leer("boletoEmitido");

    if (boletoGuardado) {
        pintarBoleto(boletoGuardado);
        mostrarFase(faseBoleto);

    } else if (hayReserva) {
        mostrarFase(faseDatos);
        prepararFormulario();

    } else {
        cargarReservasGuardadas();
    }
}

inicializarBoleto();

/* ========== BOTONES DEL BOLETO ================ */

document.getElementById("botonImprimir")
    .addEventListener("click", function () {
        window.print();
    });

document.getElementById("botonNuevaReserva")
    .addEventListener("click", function () {
        [
            "rutaSeleccionada",
            "servicioSeleccionado",
            "reservaBus",
            "asientosSeleccionados",
            "equipajeSeleccionado",
            "boletoEmitido"
        ].forEach(function (clave) {
            localStorage.removeItem(clave);
        });
    });
