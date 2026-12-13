SGCC - Prototipo académico de escritorio Java Swing

REQUISITOS: JDK 17 o superior y Apache NetBeans 27.

ABRIR: NetBeans > File > Open Project; si no reconoce el proyecto, File > New Project > Java with Ant > Java Application, crear un proyecto nuevo y copiar la carpeta src/sgcc al paquete fuente. Ejecutar sgcc.Main.

USUARIO DEMOSTRACIÓN: admin
CLAVE DEMOSTRACIÓN: admin123
CAMBIE LA CLAVE EN UNA EVOLUCIÓN POSTERIOR. Es una credencial pública de demostración, NO apta para producción.

DATOS: se guardan localmente en el archivo sgcc_datos.dat en la carpeta personal del usuario. Haga copia de seguridad de ese archivo si lo necesita. No usar información real ni sensible.

FUNCIONES: inicio de sesión, clientes, facturas, abonos y reporte de cartera. Los pagos se validan para no exceder el saldo.

LIMITACIONES: prototipo académico local; sin servidor ni acceso concurrente, sin integración bancaria, fiscal o SAP, sin pruebas automatizadas exhaustivas. La persistencia Java serializada es solo para demostración.

DESARROLLO: proyecto de referencia basado en el diseño del Avance 1; revisar, comprender, adaptar y documentar el código antes de cualquier entrega evaluada.
