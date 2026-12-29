#include <Wire.h>
#include <LiquidCrystal_I2C.h>

#define TRIG1 2
#define ECHO1 3

#define TRIG2 4
#define ECHO2 5

#define TRIG3 6
#define ECHO3 7

#define TRIG_ENTRY 8
#define ECHO_ENTRY 9

#define THRESHOLD 10
#define ENTRY_THRESHOLD 30

LiquidCrystal_I2C lcd(0x27, 16, 2);

long readDistance(int trigPin, int echoPin) {
  digitalWrite(trigPin, LOW);
  delayMicroseconds(2);

  digitalWrite(trigPin, HIGH);
  delayMicroseconds(10);
  digitalWrite(trigPin, LOW);

  long duration = pulseIn(echoPin, HIGH, 30000);

  if (duration == 0) return -1;

  return duration * 0.034 / 2;
}

int getSlotStatus(long distance) {
  if (distance < 0) return -1;
  if (distance <= THRESHOLD) return 1;
  return 0;
}

void setup() {
  Serial.begin(115200);

  pinMode(TRIG1, OUTPUT);
  pinMode(ECHO1, INPUT);

  pinMode(TRIG2, OUTPUT);
  pinMode(ECHO2, INPUT);

  pinMode(TRIG3, OUTPUT);
  pinMode(ECHO3, INPUT);

  pinMode(TRIG_ENTRY, OUTPUT);
  pinMode(ECHO_ENTRY, INPUT);

  lcd.init();
  lcd.backlight();

  lcd.setCursor(0, 0);
  lcd.print("SMARTPARK READY");

  delay(1500);
  lcd.clear();

  Serial.println("SMARTPARK 3 SLOT SYSTEM STARTED");
}

void loop() {
  long d1 = readDistance(TRIG1, ECHO1);
  delay(60);

  long d2 = readDistance(TRIG2, ECHO2);
  delay(60);

  long d3 = readDistance(TRIG3, ECHO3);
  delay(60);

  long entryDistance = readDistance(TRIG_ENTRY, ECHO_ENTRY);
  delay(60);

  int slot1 = getSlotStatus(d1);
  int slot2 = getSlotStatus(d2);
  int slot3 = getSlotStatus(d3);

  int available = 0;
  int occupied = 0;

  if (slot1 == 0) available++;
  if (slot2 == 0) available++;
  if (slot3 == 0) available++;

  if (slot1 == 1) occupied++;
  if (slot2 == 1) occupied++;
  if (slot3 == 1) occupied++;

  int entryDetected = 0;

  if (entryDistance >= 0 &&
      entryDistance <= ENTRY_THRESHOLD) {
    entryDetected = 1;
  }

  lcd.setCursor(0, 0);
  lcd.print("Avail:");
  lcd.print(available);
  lcd.print(" Occ:");
  lcd.print(occupied);
  lcd.print("   ");

  lcd.setCursor(0, 1);

  if (entryDistance < 0) {
    lcd.print("Entry: SENSOR ERR");
  } else if (entryDetected) {
    lcd.print("Vehicle Detected ");
  } else {
    lcd.print("Entry: Clear     ");
  }

  Serial.print("{\"slot1\":");
  Serial.print(slot1);

  Serial.print(",\"slot2\":");
  Serial.print(slot2);

  Serial.print(",\"slot3\":");
  Serial.print(slot3);

  Serial.print(",\"entryDetected\":");
  Serial.print(entryDetected);

  Serial.print(",\"available\":");
  Serial.print(available);

  Serial.print(",\"occupied\":");
  Serial.print(occupied);

  Serial.println("}");

  delay(500);
}