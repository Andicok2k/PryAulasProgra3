# Aulas de estudio - Biblioteca UDLA

Sistema para reservar aulas de estudio de la biblioteca sin hacer fila: asigna el aula mas ajustada al grupo, detecta conflictos de horario y maneja una lista de espera. Java + Swing, datos en memoria.

Equipo: Andres, Jose y Kevin.

## Abrir y ejecutar

1. IntelliJ: **File > Open** y elegir esta carpeta.
2. **File > Project Structure > Project > SDK**: el mismo JDK que usan en clase.
3. Si `src` no sale azul: clic derecho > **Mark Directory as > Sources Root**.
4. `Ventana` abre el programa. `PruebasConsola` corre 20 casos de verificacion en consola.

## Reparto

| Responsable | Rama | Archivos |
|---|---|---|
| Andres | `m1-m2-apoyo` | `SistemaSalas`, `SistemaUsuarios` |
| Jose | `m3-reservas` | `SistemaReservas` |
| Kevin | `m5-espera` | `SistemaEspera` |

Cada metodo por completar dice `// TODO` y lanza "Pendiente". Los pasos estan en su comentario.
Al completarlo se borra la linea `throw new UnsupportedOperationException(...)`.

## Estructuras y algoritmos

| Parte | Estructura o algoritmo | Costo |
|---|---|---|
| Aulas por ID (M1) | `ArrayList` ordenado con burbuja + busqueda binaria | ordenar O(n^2), buscar O(log n) |
| Filtrar aulas (M1) | Busqueda lineal | O(n) |
| Aula mas ajustada (M1) | Busqueda lineal + burbuja por capacidad | O(n^2) |
| Usuarios por Banner (M2) | `HashMap` | O(1) promedio |
| Conflicto de horario (M3) | `HashMap` de `TreeMap`, con `floorEntry` y `ceilingEntry` | O(log r) |
| Lista de espera (M5) | `PriorityQueue` con comparador | entrar y salir O(log n) |
| Mostrar la cola (M5) | Copia a `ArrayList` + burbuja | O(n^2) |

## Reglas

- Biblioteca de 08:00 a 21:00, reservas de maximo 2 horas.
- Maximo 2 reservas por persona al dia.
- Las faltas solo aplican a estudiantes y profesores.
- Pendiente para la entrega final: M4 (check-in, no-show y sanciones).

## Datos iniciales

Cada sistema carga los suyos en `predefinir()`: 7 aulas, 5 usuarios (A001 a A004 y A009, recepcion) y 2 reservas para manana. Son ficticios.
