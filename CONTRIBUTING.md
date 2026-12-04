# Cómo contribuir

## Flujo de trabajo

1. Cree una rama desde `main`: `feature/<tema>`, `fix/<tema>` o `docs/<tema>`.
2. Haga cambios pequeños y con pruebas.
3. Ejecute `mvn test` dentro de `backend-web/` antes de subir.
4. Abra un Pull Request; la integración continua debe pasar.

## Mensajes de commit

Se usa el formato de commits convencionales:

```
feat: agrega filtro de pedidos por estado
fix: corrige el escape de datos en el historial
docs: actualiza la guía de instalación
test: agrega pruebas del limitador de intentos
refactor: extrae interfaz de repositorio
```

## Lista de revisión antes de un Pull Request

- [ ] Compila sin advertencias.
- [ ] Las pruebas pasan, y hay pruebas para lo nuevo.
- [ ] Los datos que se muestran en las vistas usan `c:out`.
- [ ] Los formularios que cambian datos incluyen el token `_csrf`.
- [ ] No se agregaron claves ni datos personales.
- [ ] Se actualizó el CHANGELOG.

## Estilo de código

- Una clase, una responsabilidad; clases de menos de 300 líneas.
- Javadoc en clases y métodos públicos.
- Consultas siempre con `PreparedStatement`.
- Recursos con `try-with-resources`.
