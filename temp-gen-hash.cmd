@echo off
set JAR=C:\Users\Anchal\.m2\repository\org\springframework\security\spring-security-crypto\7.0.3\spring-security-crypto-7.0.3.jar
set COMMON=C:\Users\Anchal\.m2\repository\commons-logging\commons-logging\1.2\commons-logging-1.2.jar
echo import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; public class HashCheck { public static void main(String[] args){ System.out.println(new BCryptPasswordEncoder().encode("password")); } } > HashCheck.java
javac -cp "%JAR%;%COMMON%" HashCheck.java
java -cp ".;%JAR%;%COMMON%" HashCheck > bcrypt.out 2>&1
del HashCheck.java
del HashCheck.class