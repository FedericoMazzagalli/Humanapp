package com.example.data.repository

import com.example.data.local.TrackEntity

object GuidedExperiencesCatalog {

    private const val FOLDER_GUIADAS = "/storage/emulated/0/Music/ExperienciasGuiadas"

    fun getAllGuidedTracks(): List<TrackEntity> = listOf(
        // Narración / Reconciliación
        TrackEntity(
            id = 201L,
            title = "Reconciliación con el Pasado",
            artist = "Silo",
            album = "Narraciones",
            durationMs = 320000L,
            contentUri = "synth://201",
            artUri = "drawable/img_humanapp_separator",
            folderPath = FOLDER_GUIADAS,
            isFavorite = true,
            genre = "Experiencias Guiadas • Narraciones",
            lyrics = """
                [00:04.00] Experiencia Guiada: Reconciliación con el Pasado.
                [00:14.00] Busca una postura cómoda, afloja el cuerpo y cierra los ojos suavemente.
                [00:26.00] Respira profundo y permite que tu mente se aquiete en el silencio interior.
                [00:40.00] Evoca una escena de tu pasado que aún hoy despierte tensión o contradicción.
                [00:56.00] Observa esa escena a distancia, sin juzgar, como quien contempla una imagen lejana.
                [01:14.00] Mira a las personas que estaban allí y comprende sus límites y temores de aquel momento.
                [01:32.00] Mírate a ti mismo en esa situación, reconociendo tus propias búsquedas y heridas.
                [01:52.00] Suelta el reproche y abre un espacio cálido de comprensión y reconciliación interior.
                [02:14.00] Siente una luz serena que envuelve la escena y la integra en paz con tu presente.
                [02:38.00] Toma una respiración profunda y regresa suavemente con una sensación de alivio y unidad.
            """.trimIndent(),
            fileSize = 12800000L
        ),
        // 9 Juegos de Imágenes
        TrackEntity(
            id = 202L,
            title = "El Descenso",
            artist = "Silo",
            album = "Juegos de Imágenes",
            durationMs = 280000L,
            contentUri = "synth://202",
            artUri = "drawable/img_guiadas_separator",
            folderPath = FOLDER_GUIADAS,
            isFavorite = true,
            genre = "Experiencias Guiadas • Juegos de Imágenes",
            lyrics = """
                [00:04.00] Juego de Imágenes: El Descenso.
                [00:14.00] Cierra los ojos, suelta las tensiones del rostro y respira con calma.
                [00:26.00] Te encuentras ante la entrada de un sendero que desciende hacia las profundidades de la tierra.
                [00:42.00] Comienzas a bajar paso a paso por escalones de piedra iluminados por una tenue claridad.
                [01:00.00] A medida que desciendes, dejas atrás los ruidos cotidianos y las preocupaciones externas.
                [01:20.00] En lo profundo aparecen sombras e imágenes antiguas; las observas con serenidad y sin temor.
                [01:42.00] En el centro de la caverna más honda descubres una fuente silenciosa de luz dorada.
                [02:04.00] Te acercas a esa luz cálida que disuelve toda oscuridad y renueva tu energía interior.
                [02:26.00] Con esa fuerza en tu pecho, inicias el ascenso sereno hacia la superficie luminosa.
            """.trimIndent(),
            fileSize = 11200000L
        ),
        TrackEntity(
            id = 203L,
            title = "Las Nubes",
            artist = "Silo",
            album = "Juegos de Imágenes",
            durationMs = 260000L,
            contentUri = "synth://203",
            artUri = "drawable/img_guiadas_separator",
            folderPath = FOLDER_GUIADAS,
            isFavorite = false,
            genre = "Experiencias Guiadas • Juegos de Imágenes",
            lyrics = """
                [00:04.00] Juego de Imágenes: Las Nubes.
                [00:14.00] Descansa tu cuerpo en una postura cómoda y dirige la mirada hacia un cielo abierto.
                [00:28.00] Ves pasar nubes suaves de distintas formas y tonos desplazándose con lentitud.
                [00:44.00] Cada nube representa un pensamiento, un recuerdo o una inquietud del día.
                [01:02.00] No intentas detenerlas ni cambiarlas; simplemente las observas cruzar el horizonte.
                [01:22.00] Poco a poco las nubes se disuelven en la amplitud azul y silenciosa del firmamento.
                [01:44.00] Permaneces contemplando el espacio transparente, claro y sin límites que queda tras ellas.
            """.trimIndent(),
            fileSize = 10400000L
        ),
        TrackEntity(
            id = 204L,
            title = "Los Disfraces",
            artist = "Silo",
            album = "Juegos de Imágenes",
            durationMs = 295000L,
            contentUri = "synth://204",
            artUri = "drawable/img_hero_banner",
            folderPath = FOLDER_GUIADAS,
            isFavorite = false,
            genre = "Experiencias Guiadas • Juegos de Imágenes",
            lyrics = """
                [00:04.00] Juego de Imágenes: Los Disfraces.
                [00:15.00] Imagina que entras en una sala tranquila con grandes espejos frente a ti.
                [00:30.00] En el reflejo ves los distintos disfraces y roles que usas ante los demás cada día.
                [00:48.00] Observas las máscaras de exigencia, de prisa, de defensa o de apariencia.
                [01:08.00] Con suavidad y gratitud, te vas quitando cada disfraz y lo dejas a un lado.
                [01:28.00] Te sientes cada vez más liviano, transparente y libre de cargas ajenas.
                [01:50.00] Frente al espejo queda únicamente tu presencia auténtica, serena y verdadera.
            """.trimIndent(),
            fileSize = 11800000L
        ),
        TrackEntity(
            id = 206L,
            title = "El Animal",
            artist = "Silo",
            album = "Juegos de Imágenes",
            durationMs = 270000L,
            contentUri = "synth://206",
            artUri = "drawable/img_humanapp_separator",
            folderPath = FOLDER_GUIADAS,
            isFavorite = false,
            genre = "Experiencias Guiadas • Juegos de Imágenes",
            lyrics = """
                [00:04.00] Juego de Imágenes: El Animal.
                [00:15.00] Relaja el cuerpo y visualiza un claro sereno en medio de un bosque antiguo.
                [00:32.00] Entre la vegetación se acerca un animal que simboliza tu fuerza vital e instintiva.
                [00:50.00] Observas su porte, su mirada y la energía natural con la que se mueve hacia ti.
                [01:10.00] Sin miedo, tiendes tu mano y estableces un vínculo de respeto y amistad profunda.
                [01:30.00] Sientes cómo esa vitalidad limpia se armoniza con tu calma y tu propósito consciente.
                [01:52.00] Despides al animal en paz, conservando su fuerza tranquila en todo tu ser.
            """.trimIndent(),
            fileSize = 10800000L
        ),
        TrackEntity(
            id = 207L,
            title = "El Trineo",
            artist = "Silo",
            album = "Juegos de Imágenes",
            durationMs = 275000L,
            contentUri = "synth://207",
            artUri = "drawable/img_guiadas_separator",
            folderPath = FOLDER_GUIADAS,
            isFavorite = false,
            genre = "Experiencias Guiadas • Juegos de Imágenes",
            lyrics = """
                [00:04.00] Juego de Imágenes: El Trineo.
                [00:15.00] Imagina una amplia ladera cubierta de nieve limpia bajo un cielo luminoso.
                [00:30.00] Subes a un trineo ligero y tomas con firmeza las riendas de su dirección.
                [00:48.00] Comienzas a deslizarte ganando impulso, sintiendo el aire fresco en tu rostro.
                [01:08.00] Aprendes a equilibrar la velocidad y el rumbo sorteando obstáculos con destreza.
                [01:28.00] Llegas al valle abierto donde el trineo se detiene suavemente en una planicie serena.
                [01:50.00] Reconoces la alegría de conducir tu propio movimiento con claridad y confianza.
            """.trimIndent(),
            fileSize = 11000000L
        ),
        TrackEntity(
            id = 208L,
            title = "El Deshollinador",
            artist = "Silo",
            album = "Juegos de Imágenes",
            durationMs = 265000L,
            contentUri = "synth://208",
            artUri = "drawable/img_playlist_fav",
            folderPath = FOLDER_GUIADAS,
            isFavorite = false,
            genre = "Experiencias Guiadas • Juegos de Imágenes",
            lyrics = """
                [00:04.00] Juego de Imágenes: El Deshollinador.
                [00:16.00] Visualiza una casa cálida cuyo hogar acumula hollín y cenizas de viejos inviernos.
                [00:32.00] Llega un deshollinador amable dispuesto a limpiar los conductos obstruidos.
                [00:50.00] Observas cómo barre las impurezas acumulada, dejando pasar el aire libre y limpio.
                [01:12.00] Sientes esa limpieza en tu propia respiración, despejando tensiones antiguas.
                [01:34.00] Ahora el fuego vuelve a arder claro y luminoso, llenando la casa de calor sereno.
            """.trimIndent(),
            fileSize = 10600000L
        ),
        TrackEntity(
            id = 209L,
            title = "El Ascenso",
            artist = "Silo",
            album = "Juegos de Imágenes",
            durationMs = 290000L,
            contentUri = "synth://209",
            artUri = "drawable/img_guiadas_separator",
            folderPath = FOLDER_GUIADAS,
            isFavorite = true,
            genre = "Experiencias Guiadas • Juegos de Imágenes",
            lyrics = """
                [00:04.00] Juego de Imágenes: El Ascenso.
                [00:15.00] Te encuentras al pie de una alta montaña cuyo sendero asciende hacia la cumbre.
                [00:32.00] Comienzas a subir con ritmo pausado, sintiendo la firmeza de cada paso.
                [00:52.00] Al ganar altura, el paisaje se amplía y los problemas cotidianos se ven pequeños abajo.
                [01:14.00] Llegas a la cima bañada por una luz clara y un silencio vasto y profundo.
                [01:36.00] Contemplas todo el horizonte con lucidez, apertura y un sentido renovado de dirección.
            """.trimIndent(),
            fileSize = 11600000L
        ),
        TrackEntity(
            id = 210L,
            title = "Avances y Retrocesos",
            artist = "Silo",
            album = "Juegos de Imágenes",
            durationMs = 285000L,
            contentUri = "synth://210",
            artUri = "drawable/img_hero_banner",
            folderPath = FOLDER_GUIADAS,
            isFavorite = false,
            genre = "Experiencias Guiadas • Juegos de Imágenes",
            lyrics = """
                [00:04.00] Juego de Imágenes: Avances y Retrocesos.
                [00:16.00] Caminas por una senda junto al mar observando el vaivén rítmico de las olas.
                [00:34.00] A veces sientes que das pasos hacia adelante y otras veces que retrocedes para tomar impulso.
                [00:54.00] Comprendes que en la naturaleza todo crece mediante ciclos de expansión y recogimiento.
                [01:16.00] Aceptas tus propios ritmos sin impaciencia, confiando en la dirección profunda de tu marcha.
                [01:40.00] Continúas caminando en armonía con el oleaje sereno de la vida.
            """.trimIndent(),
            fileSize = 11400000L
        ),
        TrackEntity(
            id = 211L,
            title = "El Minero",
            artist = "Silo",
            album = "Juegos de Imágenes",
            durationMs = 300000L,
            contentUri = "synth://211",
            artUri = "drawable/img_humanapp_separator",
            folderPath = FOLDER_GUIADAS,
            isFavorite = false,
            genre = "Experiencias Guiadas • Juegos de Imágenes",
            lyrics = """
                [00:04.00] Juego de Imágenes: El Minero.
                [00:16.00] Con una pequeña lámpara en la frente, avanzas por una galería subterránea tranquila.
                [00:34.00] Buscas entre las rocas aquello que tiene un valor genuino y duradero para tu vida.
                [00:54.00] Apartas con paciencia capas de rutina y ruido hasta percibir un destello cálido.
                [01:16.00] Descubres una gema luminosa que irradia claridad en medio de la roca silenciosa.
                [01:40.00] Guardas ese tesoro interior junto a tu pecho y emprendes el regreso lleno de sentido.
            """.trimIndent(),
            fileSize = 12000000L
        ),
        // 14 Narraciones
        TrackEntity(
            id = 205L,
            title = "El Niño",
            artist = "Silo",
            album = "Narraciones",
            durationMs = 310000L,
            contentUri = "synth://205",
            artUri = "drawable/img_playlist_fav",
            folderPath = FOLDER_GUIADAS,
            isFavorite = true,
            genre = "Experiencias Guiadas • Narraciones",
            lyrics = """
                [00:04.00] Narración: El Niño.
                [00:16.00] Recorres un paisaje familiar de tu infancia hasta encontrarte con el niño que fuiste.
                [00:34.00] Te acercas con ternura y miras sus ojos llenos de asombro, sueños y también temores.
                [00:54.00] Escuchas en silencio lo que aquel niño necesitaba decir y no pudo expresar entonces.
                [01:16.00] Le ofreces tu abrazo protector, tu comprensión presente y la certeza de que no está solo.
                [01:40.00] Sientes cómo la alegría inocente de aquella etapa se integra con tu madurez actual.
            """.trimIndent(),
            fileSize = 12400000L
        ),
        TrackEntity(
            id = 212L,
            title = "El Enemigo",
            artist = "Silo",
            album = "Narraciones",
            durationMs = 315000L,
            contentUri = "synth://212",
            artUri = "drawable/img_humanapp_separator",
            folderPath = FOLDER_GUIADAS,
            isFavorite = false,
            genre = "Experiencias Guiadas • Narraciones",
            lyrics = """
                [00:04.00] Narración: El Enemigo.
                [00:16.00] En una escena serena te encuentras frente a quien has considerado tu adversario o enemigo.
                [00:36.00] Observas la tensión y la armadura que ambos llevan puesta por temor o desconfianza.
                [00:58.00] Poco a poco descubres en su rostro los mismos sufrimientos y fragilidades humanas que hay en ti.
                [01:22.00] Dejas caer tus defensas internas y extiendes un gesto sincero de paz y desapego.
                [01:46.00] El conflicto se disuelve en silencio, dejándote libre de odio y liviano de espíritu.
            """.trimIndent(),
            fileSize = 12600000L
        ),
        TrackEntity(
            id = 213L,
            title = "El Gran Error",
            artist = "Silo",
            album = "Narraciones",
            durationMs = 305000L,
            contentUri = "synth://213",
            artUri = "drawable/img_hero_banner",
            folderPath = FOLDER_GUIADAS,
            isFavorite = false,
            genre = "Experiencias Guiadas • Narraciones",
            lyrics = """
                [00:04.00] Narración: El Gran Error.
                [00:16.00] Miras hacia atrás el camino recorrido y reconoces un error importante que aún te pesa.
                [00:36.00] En lugar de castigarte con culpa, contemplas lo ocurrido con mirada comprensiva.
                [00:58.00] Entiendes qué aprendiste de aquella caída y qué dirección verdadera se abrió después.
                [01:20.00] Perdonas tus propios tropiezos y transformas la experiencia en sabiduría serena.
                [01:44.00] Siges adelante más consciente, humilde y reconciliado con tu historia.
            """.trimIndent(),
            fileSize = 12200000L
        ),
        TrackEntity(
            id = 214L,
            title = "La Nostalgia",
            artist = "Silo",
            album = "Narraciones",
            durationMs = 295000L,
            contentUri = "synth://214",
            artUri = "drawable/img_guiadas_separator",
            folderPath = FOLDER_GUIADAS,
            isFavorite = false,
            genre = "Experiencias Guiadas • Narraciones",
            lyrics = """
                [00:04.00] Narración: La Nostalgia.
                [00:16.00] Sientes esa dulce melancolía por tiempos, lugares o afectos que quedaron atrás.
                [00:36.00] Observas que la nostalgia no busca volver al ayer, sino recordar algo profundo y vivo en ti.
                [00:58.00] Agradeces todo lo valioso vivido y permites que su esencia ilumine el instante presente.
                [01:22.00] La tristeza se transforma en gratitud tranquila y apertura hacia lo que está por nacer.
            """.trimIndent(),
            fileSize = 11800000L
        ),
        TrackEntity(
            id = 215L,
            title = "La Pareja Ideal",
            artist = "Silo",
            album = "Narraciones",
            durationMs = 310000L,
            contentUri = "synth://215",
            artUri = "drawable/img_playlist_fav",
            folderPath = FOLDER_GUIADAS,
            isFavorite = false,
            genre = "Experiencias Guiadas • Narraciones",
            lyrics = """
                [00:04.00] Narración: La Pareja Ideal.
                [00:16.00] Contemplas las expectativas e imágenes ideales que solemos proyectar sobre quien amamos.
                [00:36.00] Reconoces cuándo exigimos que el otro complete nuestros propios vacíos internos.
                [00:58.00] Sueltas esa imagen rígida para dar lugar al encuentro real, libre y afectuoso.
                [01:22.00] Descubres que el amor genuino florece desde la plenitud compartida y el respeto mutuo.
            """.trimIndent(),
            fileSize = 12400000L
        ),
        TrackEntity(
            id = 216L,
            title = "El Resentimiento",
            artist = "Silo",
            album = "Narraciones",
            durationMs = 325000L,
            contentUri = "synth://216",
            artUri = "drawable/img_humanapp_separator",
            folderPath = FOLDER_GUIADAS,
            isFavorite = true,
            genre = "Experiencias Guiadas • Narraciones",
            lyrics = """
                [00:04.00] Narración: El Resentimiento.
                [00:16.00] Identificas en tu interior aquella vieja herida o agravio que aún guardas como una brasa.
                [00:38.00] Sientes cómo sostener el rencor ata tu energía al pasado y oscurece el presente.
                [01:00.00] Decides abrir las manos con valentía y dejar caer esa carga pesada en aguas tranquilas.
                [01:24.00] Una profunda sensación de descanso y libertad recorre todo tu pecho.
            """.trimIndent(),
            fileSize = 13000000L
        ),
        TrackEntity(
            id = 217L,
            title = "La Protectora de la Vida",
            artist = "Silo",
            album = "Narraciones",
            durationMs = 330000L,
            contentUri = "synth://217",
            artUri = "drawable/img_guiadas_separator",
            folderPath = FOLDER_GUIADAS,
            isFavorite = true,
            genre = "Experiencias Guiadas • Narraciones",
            lyrics = """
                [00:04.00] Narración: La Protectora de la Vida.
                [00:16.00] En momentos de incertidumbre, evocas una presencia luminosa que ampara y cuida la vida.
                [00:38.00] Sientes su calidez cercana, serena y llena de sabiduría silenciosa.
                [01:00.00] Entregas tus miedos cotidianos y recibes una profunda sensación de confianza y amparo.
                [01:24.00] Esa fuerza protectora permanece viva en tu centro, acompañando cada paso que das.
            """.trimIndent(),
            fileSize = 13200000L
        ),
        TrackEntity(
            id = 218L,
            title = "La Acción Salvadora",
            artist = "Silo",
            album = "Narraciones",
            durationMs = 300000L,
            contentUri = "synth://218",
            artUri = "drawable/img_hero_banner",
            folderPath = FOLDER_GUIADAS,
            isFavorite = false,
            genre = "Experiencias Guiadas • Narraciones",
            lyrics = """
                [00:04.00] Narración: La Acción Salvadora.
                [00:16.00] Imaginas una situación en la que el desánimo o la confusión parecen cerrar las salidas.
                [00:38.00] Entonces realizas un gesto generoso y desinteresado hacia alguien que necesita ayuda.
                [01:00.00] Al dar lo mejor de ti sin esperar recompensa, tu propia oscuridad se disipa de inmediato.
                [01:24.00] Comprendes que la acción bondadosa y coherente libera y eleva a quien la realiza.
            """.trimIndent(),
            fileSize = 12000000L
        ),
        TrackEntity(
            id = 219L,
            title = "Las Falsas Esperanzas",
            artist = "Silo",
            album = "Narraciones",
            durationMs = 295000L,
            contentUri = "synth://219",
            artUri = "drawable/img_playlist_fav",
            folderPath = FOLDER_GUIADAS,
            isFavorite = false,
            genre = "Experiencias Guiadas • Narraciones",
            lyrics = """
                [00:04.00] Narración: Las Falsas Esperanzas.
                [00:16.00] Observas las promesas ilusorias y espejismos con los que a veces postergamos vivir hoy.
                [00:38.00] Ves cómo esperar soluciones mágicas desde afuera te aleja de tu propia fuerza real.
                [01:00.00] Despiertas con serenidad al presente concreto, asumiendo tus elecciones con lucidez.
                [01:24.00] Desde los pies firmes en la tierra nace una esperanza auténtica, activa y serena.
            """.trimIndent(),
            fileSize = 11800000L
        ),
        TrackEntity(
            id = 220L,
            title = "La Repetición",
            artist = "Silo",
            album = "Narraciones",
            durationMs = 305000L,
            contentUri = "synth://220",
            artUri = "drawable/img_humanapp_separator",
            folderPath = FOLDER_GUIADAS,
            isFavorite = false,
            genre = "Experiencias Guiadas • Narraciones",
            lyrics = """
                [00:04.00] Narración: La Repetición.
                [00:16.00] Contemplas una escena donde los mismos hábitos y respuestas automáticas se repiten en círculo.
                [00:38.00] Reconoces el mecanismo que te hace volver siempre al mismo punto de cansancio.
                [01:00.00] En medio de la ronda, te detienes un instante, respiras hondo y eliges un rumbo distinto.
                [01:24.00] Se abre un sendero nuevo e inexplorado que rompe la inercia con aire fresco y libertad.
            """.trimIndent(),
            fileSize = 12200000L
        ),
        TrackEntity(
            id = 221L,
            title = "El Viaje",
            artist = "Silo",
            album = "Narraciones",
            durationMs = 340000L,
            contentUri = "synth://221",
            artUri = "drawable/img_guiadas_separator",
            folderPath = FOLDER_GUIADAS,
            isFavorite = true,
            genre = "Experiencias Guiadas • Narraciones",
            lyrics = """
                [00:04.00] Narración: El Viaje.
                [00:16.00] Preparas un equipaje ligero y emprendes una travesía hacia tierras desconocidas.
                [00:38.00] Cruzas valles, ríos y ciudades observando con asombro cada etapa del camino.
                [01:00.00] Descubres que el verdadero sentido del viaje no está solo al llegar, sino en cómo miras al andar.
                [01:24.00] Regresas con el corazón ensanchado, sabiendo que todo encuentro es parte de una gran unidad.
            """.trimIndent(),
            fileSize = 13600000L
        ),
        TrackEntity(
            id = 222L,
            title = "El Festival",
            artist = "Silo",
            album = "Narraciones",
            durationMs = 315000L,
            contentUri = "synth://222",
            artUri = "drawable/img_app_icon",
            folderPath = FOLDER_GUIADAS,
            isFavorite = false,
            genre = "Experiencias Guiadas • Narraciones",
            lyrics = """
                [00:04.00] Narración: El Festival.
                [00:16.00] Llegas a una plaza iluminada donde personas de todos los orígenes celebran la vida juntas.
                [00:38.00] Escuchas música alegre, risas sinceras y compartes el entusiasmo del encuentro fraterno.
                [01:00.00] Sientes que desaparecen las barreras y que eres parte de una gran comunidad humana.
                [01:24.00] Llevas contigo la alegría luminosa de celebrar la existencia compartida.
            """.trimIndent(),
            fileSize = 12600000L
        ),
        TrackEntity(
            id = 223L,
            title = "La Agonía",
            artist = "Silo",
            album = "Narraciones",
            durationMs = 320000L,
            contentUri = "synth://223",
            artUri = "drawable/img_hero_banner",
            folderPath = FOLDER_GUIADAS,
            isFavorite = false,
            genre = "Experiencias Guiadas • Narraciones",
            lyrics = """
                [00:04.00] Narración: La Agonía.
                [00:16.00] Te encuentras ante el cierre de una etapa importante y miras frente a frente lo transitorio.
                [00:38.00] Acompañas con calma y respeto ese momento de soltar lo que ya cumplió su ciclo.
                [01:00.00] Más allá del apego, aparece una quietud profunda y una aceptación luminosa.
                [01:24.00] Sientes que aquello que da sentido a la vida permanece intacto y trasciende todo temor.
            """.trimIndent(),
            fileSize = 12800000L
        ),
        TrackEntity(
            id = 224L,
            title = "La Muerte",
            artist = "Silo",
            album = "Narraciones",
            durationMs = 335000L,
            contentUri = "synth://224",
            artUri = "drawable/img_humanapp_separator",
            folderPath = FOLDER_GUIADAS,
            isFavorite = false,
            genre = "Experiencias Guiadas • Narraciones",
            lyrics = """
                [00:04.00] Narración: La Muerte.
                [00:16.00] En profundo silencio interior contemplas el horizonte infinito más allá del tiempo cotidiano.
                [00:38.00] Sueltas el miedo y observas la vida entera como un trayecto breve y valioso de sentido.
                [01:00.00] Emerge una paz inmensa, clara y compasiva hacia ti mismo y hacia todos los seres.
                [01:24.00] Vuelves al instante presente con gratitud y el firme deseo de amar y construir lo verdadero.
            """.trimIndent(),
            fileSize = 13400000L
        )
    )
}
