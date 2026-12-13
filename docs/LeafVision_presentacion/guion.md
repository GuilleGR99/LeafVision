# 2. Contexto y objetivo

La gestión y conservación de los espacios naturales requiere disponer de información actualizada sobre las especies vegetales presentes en cada entorno.

Sin embargo, realizar inventarios de vegetación puede ser un proceso laborioso, especialmente cuando hay que identificar un elevado número de ejemplares y se necesitan conocimientos botánicos específicos.

Para abordar esta problemática, LeafVision propone utilizar técnicas de visión artificial para automatizar parcialmente este proceso.

Nuestro objetivo es desarrollar una aplicación de escritorio que permita identificar especies vegetales a partir de imágenes y sirva como herramienta de apoyo para tareas de gestión y conservación medioambiental.

# 3. Solución propuesta y arquitectura general

Para implementar esta solución hemos planteado una arquitectura dividida en tres componentes principales.

En primer lugar, una aplicación de escritorio desarrollada en Java y JavaFX, que proporciona la interfaz de usuario y permite gestionar las cuentas y seleccionar las imágenes.

En segundo lugar, un servidor desarrollado en Python que recibe las imágenes y ejecuta el modelo de visión artificial mediante PyTorch. La comunicación entre ambos componentes se ha diseñado mediante TCP.

Por último, una base de datos MySQL destinada a gestionar los usuarios y almacenar el historial de identificaciones.

Esta separación permite mantener diferenciadas las responsabilidades de cada módulo.

# 4. Modelo de visión artificial

Para la identificación de especies hemos desarrollado un clasificador basado en MobileNetV3 Small, una arquitectura convolucional preentrenada sobre ImageNet.

Hemos aplicado transferencia de aprendizaje, adaptando la capa clasificadora a nuestro conjunto de datos, compuesto por 4.427 imágenes distribuidas en 48 clases.

Para evaluar el modelo reservamos un conjunto de test de 663 imágenes. Sobre este conjunto hemos obtenido una exactitud del 93,51 % y un F1-score macro del 93,31 %.

Estos resultados muestran que el modelo obtiene un buen rendimiento clasificando las especies incluidas en el conjunto de datos. Por tanto, su capacidad de identificación está limitada a esas 48 clases.

# 5. Aplicación de escritorio

La aplicación de escritorio constituye el punto de interacción con el usuario. Hemos desarrollado una interfaz gráfica en JavaFX que contempla los principales flujos de uso del sistema.

Entre las funcionalidades previstas se encuentran el registro y la autenticación, la selección de imágenes, la visualización de resultados y la consulta del historial de identificaciones.

También hemos desarrollado las vistas de perfil y detalle de los análisis.

# 6. Persistencia y comunicación

Para la comunicación entre la aplicación y el servidor de procesamiento hemos definido un protocolo TCP.

Este protocolo contempla la transmisión de imágenes en formato binario y una respuesta estructurada en JSON con el resultado de la inferencia. Actualmente, el servidor Python implementa esta comunicación, aunque todavía está pendiente desarrollar el cliente Java.

Por otro lado, hemos desarrollado el módulo de persistencia sobre MySQL, utilizando JDBC y el patrón DAO para separar el acceso a datos de la lógica de la aplicación.

La base de datos contempla la gestión de usuarios y el almacenamiento de sus identificaciones.

La integración de estos módulos con la interfaz de usuario todavía está pendiente.

# 7. Estado actual del desarrollo

Actualmente, el proyecto cuenta con los principales módulos desarrollados, aunque con distintos grados de avance.

La interfaz de usuario dispone de las vistas y los flujos principales, pero algunas operaciones todavía utilizan datos simulados.

El modelo de visión artificial está entrenado y evaluado, y contamos con un servidor Python capaz de recibir imágenes y ejecutar la inferencia de forma independiente.

También hemos desarrollado el esquema de persistencia y las operaciones de acceso a datos mediante JDBC.

Por último, el protocolo de comunicación TCP está definido e implementado en el servidor, aunque falta desarrollar el cliente Java.

Por tanto, el principal reto pendiente es integrar todos estos componentes y validar el funcionamiento completo del sistema.

# 8. Conclusiones y trabajo pendiente

Como conclusión, LeafVision nos ha permitido desarrollar una solución modular para abordar la identificación de especies vegetales mediante visión artificial.

Durante el proyecto hemos desarrollado los principales componentes de la arquitectura y obtenido resultados satisfactorios con el modelo de clasificación, que alcanza una exactitud del 93,51 % sobre el conjunto de test.

No obstante, todavía es necesario completar la integración entre la aplicación, el servidor de procesamiento y la base de datos, así como realizar pruebas de extremo a extremo.

También queda pendiente incorporar funcionalidades como la captura de imágenes mediante cámara.

En definitiva, contamos con una base técnica desarrollada sobre la que continuar construyendo LeafVision.