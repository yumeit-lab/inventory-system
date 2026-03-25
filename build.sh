#!/bin/bash
# 在庫管理システム ビルドスクリプト
# sqlite-jdbcをダウンロードしてコンパイル・jarを生成する

set -e  # エラー時に即座に終了する

LIB_DIR="lib"
SQLITE_JAR="sqlite-jdbc-3.45.1.0.jar"
SQLITE_URL="https://github.com/xerial/sqlite-jdbc/releases/download/3.45.1.0/${SQLITE_JAR}"
# slf4j-nop: ログ出力なしの実装（sqlite-jdbcの依存解決用）
SLF4J_API_JAR="slf4j-api-1.7.36.jar"
SLF4J_NOP_JAR="slf4j-nop-1.7.36.jar"
SLF4J_BASE="https://repo1.maven.org/maven2/org/slf4j"

echo "===== 在庫管理システム ビルド開始 ====="

# ライブラリディレクトリを作成する
mkdir -p "$LIB_DIR"

# sqlite-jdbcが未ダウンロードの場合のみダウンロードする
if [ ! -f "$LIB_DIR/$SQLITE_JAR" ]; then
    echo "sqlite-jdbcをダウンロードしています..."
    curl -L -o "$LIB_DIR/$SQLITE_JAR" "$SQLITE_URL"
    echo "ダウンロード完了: $LIB_DIR/$SQLITE_JAR"
else
    echo "sqlite-jdbc は既にダウンロード済みです。スキップします。"
fi

# slf4j-api（sqlite-jdbcの依存ライブラリ）
if [ ! -f "$LIB_DIR/$SLF4J_API_JAR" ]; then
    echo "slf4j-apiをダウンロードしています..."
    curl -L -o "$LIB_DIR/$SLF4J_API_JAR" "$SLF4J_BASE/slf4j-api/1.7.36/$SLF4J_API_JAR"
fi

# slf4j-nop（ログ出力なし実装）
if [ ! -f "$LIB_DIR/$SLF4J_NOP_JAR" ]; then
    echo "slf4j-nopをダウンロードしています..."
    curl -L -o "$LIB_DIR/$SLF4J_NOP_JAR" "$SLF4J_BASE/slf4j-nop/1.7.36/$SLF4J_NOP_JAR"
fi

# コンパイル出力ディレクトリを作成する
mkdir -p out

# すべてのJavaソースファイルを検索してコンパイルする
echo "Javaファイルをコンパイルしています..."
find main/java -name "*.java" > sources.txt
javac -encoding UTF-8 -cp "$LIB_DIR/$SQLITE_JAR:$LIB_DIR/$SLF4J_API_JAR" -d out @sources.txt
echo "コンパイル完了"

# 静的リソースファイル（HTML/CSS/JS）を出力ディレクトリにコピーする
echo "リソースファイルをコピーしています..."
cp -r main/resources/static out/

# fat-jar用の展開ディレクトリを用意する
# 依存ライブラリ（sqlite-jdbc, slf4j）のクラスをすべて展開してまとめる
mkdir -p fat
cp -r out/. fat/
cd fat
jar xf "../$LIB_DIR/$SQLITE_JAR"
jar xf "../$LIB_DIR/$SLF4J_API_JAR"
jar xf "../$LIB_DIR/$SLF4J_NOP_JAR"
cd ..

# マニフェストファイルを作成する（Main-Classのみ指定。Class-Pathは不要）
printf 'Main-Class: App\n' > manifest.txt

# jarファイルを生成する（fat-jar: すべてのクラスを1つにまとめる）
echo "jarファイルを生成しています..."
jar cfm inventory.jar manifest.txt -C fat .

# 一時ファイルを削除する
rm -f sources.txt manifest.txt
rm -rf fat

echo ""
echo "===== ビルド完了 ====="
echo "生成ファイル: inventory.jar"
echo ""
echo "起動コマンド:"
echo "  java -jar inventory.jar"
echo ""
echo "アクセスURL:"
echo "  http://localhost:8080"
