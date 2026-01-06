#!/bin/bash

JAR="app/build/libs/AppClient.jar"

# Each block = one process's input
INPUTS=(
$'2004bdlc\n2004\n1\nbatata\n1.20\n45\n1\ncebola\n2.10\n32\n1\nqueijo\n4.30\n12\n1\nbatata\n1.20\n45\n1\ncebola\n2.10\n32\n1\nqueijo\n4.30\n12\n1\nbatata\n1.20\n45\n1\ncebola\n2.10\n32\n1\nqueijo\n4.30\n12\n1\nbatata\n1.20\n45\n1\ncebola\n2.10\n32\n1\nqueijo\n4.30\n12\n1\nbatata\n1.20\n45\n1\ncebola\n2.10\n32\n1\nqueijo\n4.30\n12\n1\nbatata\n1.20\n45\n1\nbatata\n1.20\n45\n1\nbatata\n1.20\n45\n1\nbatata\n1.20\n45\n5'
$'bdlc9090\n4002\n2\nbatata\n9\n5'
$'bdlc\n1000\n2\ncebola\n7\n5'
$'quartas22\n1234\n2\nqueijo\n5\n5'
$'nsei\n2340\n3\nbatata,cebola,queijo\n5\n5'
$'gelado45\ncornettobom\n3\nbatata,cebola,queijo\n10\n5'
)

LOG_DIR="logs"
mkdir -p "$LOG_DIR"

i=1
for input in "${INPUTS[@]}"; do
  echo "▶ Starting process $i"

  echo "$input" | java -jar "$JAR" \
    > "$LOG_DIR/process_$i.out.log" \
    2> "$LOG_DIR/process_$i.err.log" &

  ((i++))
done

wait
echo "✅ All processes finished"
