# Aprende bajo (Android)

App para aprender a tocar el bajo eléctrico. La página está en `app/src/main/assets/www`.

Cada cambio en `main` compila la APK con GitHub Actions y la deja en **Releases**.

Para poder actualizar sin desinstalar, firma siempre con la misma clave: guarda en los secretos del
repositorio `KEYSTORE_B64`, `KEYSTORE_PASSWORD` y `KEY_ALIAS`. Sin ellos se usa una clave de pruebas
distinta en cada compilación.

Sonido: muestras de Karoryfer, de tonejs-instruments (CC BY 3.0), recortadas y niveladas.
Signos musicales: Bravura (SIL Open Font License).
