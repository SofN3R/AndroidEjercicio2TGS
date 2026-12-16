# Ejercicio 2: Clima Ahora

Aplicación Android que consulta un servicio REST y presenta las condiciones actuales y el pronóstico del tiempo para una ciudad.

## Cómo funciona

1. La pantalla inicia con **Bogotá** como ciudad sugerida. El usuario puede escribir otra ciudad y tocar **Buscar** o pulsar la tecla de búsqueda del teclado.
2. La app consulta el servicio de geocodificación de Open-Meteo con el nombre de la ciudad. La respuesta entrega sus coordenadas.
3. Con la latitud y longitud, la app consulta el servicio de pronóstico.
4. Convierte la respuesta JSON en datos de Kotlin y actualiza la pantalla con el clima actual y los próximos cinco días.

El servicio de pronóstico necesita coordenadas. Por eso se hacen dos solicitudes REST: una convierte el nombre de la ciudad en coordenadas y la otra obtiene el clima para esas coordenadas.

## Información que muestra

- Ciudad, región y país.
- Temperatura actual, condición e ícono.
- Sensación térmica, humedad y velocidad del viento.
- Fecha y hora reportadas por el servicio.
- Condición y temperaturas máxima y mínima de cada uno de los próximos cinco días.



## Servicio REST elegido

Aunque la prueba no especificaba una URL de servicio ni una clave para el tema de consultar la info del clima. Se eligió Open-Meteo porque ofrece geocodificación y pronóstico en JSON, con conexión HTTPS y sin requerir una clave para este uso.

- Geocodificación: https://geocoding-api.open-meteo.com/v1/search
- Pronóstico: https://api.open-meteo.com/v1/forecast
- [Documentación del pronóstico](https://open-meteo.com/en/docs)
- [Documentación de geocodificación](https://open-meteo.com/en/docs/geocoding-api)

La interfaz indica la fuente de los datos al pie de la pantalla. Las condiciones de uso y atribución del proveedor están descritas en su documentación.

## Archivos principales

- MainActivity.kt: prepara la pantalla, recibe la búsqueda y muestra los resultados, el indicador de carga o el mensaje de error.
- WeatherApi.kt: hace las solicitudes HTTP, lee el JSON y traduce los códigos de clima a texto e íconos.
- activity_main.xml: define la pantalla principal y sus tarjetas.
- item_forecast.xml: define una fila del pronóstico diario.
- AndroidManifest.xml: declara el permiso de Internet necesario para consumir el servicio.

## Decisiones técnicas y de diseño

- Las solicitudes se ejecutan en un hilo de trabajo para que la pantalla no se congele mientras espera la red. Los resultados se aplican en el hilo de interfaz de Android.
- Cada solicitud tiene un tiempo límite de conexión y lectura. Si la ciudad no aparece o el servicio responde con error, la app muestra un mensaje y permite volver a buscar.
- Se utiliza HTTPS y no se guarda una clave de API dentro del proyecto.
- La pantalla usa textos en español, fondo azul grisáceo claro, una tarjeta azul para las condiciones actuales y tarjetas blancas redondeadas para las métricas y el pronóstico.
- Los íconos son caracteres emoji para mantener el proyecto pequeño y evitar depender de imágenes externas.




