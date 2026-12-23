# language: es
@datos-cliente
Característica: Datos del cliente

  @smoke
  Escenario: Se muestran los datos personales y productos del cliente
    Dado que el usuario inició sesión
    Cuando navega a "Mis Datos"
    Entonces se muestran los datos personales:
      | Nombre    | Juan Pérez                           |
      | DNI       | 12.345.678                           |
      | Email     | juan.perez@email.com                 |
      | Teléfono  | +54 11 1234-5678                     |
      | Dirección | Av. Corrientes 1234, CABA, Argentina |
    Y se listan 3 cuentas y 3 tarjetas
