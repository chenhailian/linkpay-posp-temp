# !/bin/sh

export JAVA_HOME=/usr/local/java/jdk1.8.0_171
export JRE_HOME=$JAVA_HOME/jre

SERVICE_DIR=/home/pay-posp/posp-app
JAR_NAME=posp-app.jar
JVM_CONFIG="-Xms1G -Xmx1G"

cd $SERVICE_DIR
case "$1" in
    start)
        nohup $JRE_HOME/bin/java -jar $JVM_CONFIG $JAR_NAME >/dev/null 2>&1 &
        echo "=== start $JAR_NAME, PID: $!"
        ;;
    stop)
        PID=`ps -ef|grep $JAR_NAME|grep -v "grep"| awk '{print $2}'`
        kill $PID
        echo "=== stop $JAR_NAME: $PID"
        ;;
    restart)
        $0 stop
        sleep 1
        $0 start
        ;;
    *)
        echo "please input correct parameter"
        ;;
esac
exit 0

