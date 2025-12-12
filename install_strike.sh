#!/bin/bash

# ==========================================
#   INSTALADOR DE STRIKE (REDIS EDITION)
# ==========================================

# --- CONFIGURACIÓN ---
APP_NAME="Strike Redis"
JAR_NAME="strike-1.0-SNAPSHOT.jar"

# Usamos uno de los iconos que vi en tu proyecto.
# Puedes cambiarlo por "src/main/resources/images/icons/equipo.png" si prefieres.
ICON_SOURCE="src/main/resources/images/icons/trofeo.png"

INSTALL_DIR="$HOME/StrikeRedisApp"
DESKTOP_FILE="$HOME/.local/share/applications/strike-redis.desktop"

# Detectar la ruta absoluta de Java
JAVA_EXEC=$(which java)

if [ -z "$JAVA_EXEC" ]; then
    echo "❌ Error: No se encontró Java en el sistema."
    echo "   Por favor instala Java 21+ (ej: sudo apt install openjdk-21-jre)"
    exit 1
fi

echo "🚀 Iniciando instalación de $APP_NAME..."
echo "☕ Usando Java en: $JAVA_EXEC"

# 1. Verificar el JAR generado
TARGET_JAR="target/$JAR_NAME"

if [ ! -f "$TARGET_JAR" ]; then
    echo "❌ Error: No se encontró $TARGET_JAR"
    echo "   ⚠️  Primero debes generar el JAR."
    echo "   Ejecuta: mvn clean package"
    exit 1
fi

# 2. Crear directorio de instalación y copiar archivos
echo "📂 Creando directorio en $INSTALL_DIR..."
# Limpiar instalación previa si existe para evitar conflictos
rm -rf "$INSTALL_DIR"
mkdir -p "$INSTALL_DIR"

echo "📦 Copiando JAR..."
cp "$TARGET_JAR" "$INSTALL_DIR/$JAR_NAME"

# 3. Copiar icono
if [ -f "$ICON_SOURCE" ]; then
    echo "🖼️  Copiando icono..."
    cp "$ICON_SOURCE" "$INSTALL_DIR/icon.png"
    ICON_PATH="$INSTALL_DIR/icon.png"
else
    echo "⚠️ Icono no encontrado en $ICON_SOURCE, usando icono genérico."
    ICON_PATH="utilities-terminal"
fi

# 4. Crear lanzador .desktop
echo "📝 Creando acceso directo en el menú de aplicaciones..."
cat > "$DESKTOP_FILE" <<EOF
[Desktop Entry]
Version=1.0
Type=Application
Name=$APP_NAME
Comment=Gestión Deportiva con Redis y PostgreSQL
Exec="$JAVA_EXEC" -jar "$INSTALL_DIR/$JAR_NAME"
Icon=$ICON_PATH
Path=$INSTALL_DIR
Terminal=false
Categories=Office;Database;Java;Sport;
StartupNotify=true
EOF

# 5. Dar permisos de ejecución
chmod +x "$DESKTOP_FILE"
chmod +x "$INSTALL_DIR/$JAR_NAME"

# 6. Actualizar base de datos de escritorio
update-desktop-database "$HOME/.local/share/applications" 2>/dev/null

echo "========================================"
echo "✅ ¡INSTALACIÓN COMPLETADA CON ÉXITO!"
echo "========================================"
echo "📍 Ubicación: $INSTALL_DIR"
echo "👉 Para abrir la App:"
echo "   1. Busca 'Strike Redis' en tu menú de aplicaciones (tecla Super/Windows)."
echo "   2. O ejecuta manualmente: $JAVA_EXEC -jar $INSTALL_DIR/$JAR_NAME"
echo ""