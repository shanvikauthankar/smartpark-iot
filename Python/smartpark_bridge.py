
import serial
import json
import requests
import time

# Arduino UNO connection
SERIAL_PORT = "COM3"
BAUD_RATE = 115200

# Firebase Realtime Database
FIREBASE_URL = "https://smartpark-5390a-default-rtdb.asia-southeast1.firebasedatabase.app/smartpark"
DATABASE_PATH = "/smartpark.json"


def main():

    print("===================================")
    print("     SMARTPARK FIREBASE BRIDGE")
    print("===================================")

    try:
        arduino = serial.Serial(
            SERIAL_PORT,
            BAUD_RATE,
            timeout=3
        )

        time.sleep(2)

        print("Arduino UNO connected successfully!")
        print("SmartPark 3-slot system started.")
        print("Waiting for sensor readings...\n")

        while True:

            line = arduino.readline().decode(
                "utf-8",
                errors="ignore"
            ).strip()

            if not line:
                continue

            try:
                data = json.loads(line)

                required = [
                    "slot1",
                    "slot2",
                    "slot3",
                    "entryDetected",
                    "available",
                    "occupied"
                ]

                if not all(key in data for key in required):
                    continue

                # Display sensor readings
                print("========== SMARTPARK STATUS ==========")

                for slot in ["slot1", "slot2", "slot3"]:

                    status = data[slot]

                    if status == 0:
                        print(slot.upper(), ": AVAILABLE")

                    elif status == 1:
                        print(slot.upper(), ": OCCUPIED")

                    else:
                        print(slot.upper(), ": SENSOR ERROR")

                if data["entryDetected"] == 1:
                    print("ENTRY/EXIT: VEHICLE DETECTED")
                else:
                    print("ENTRY/EXIT: CLEAR")

                print("--------------------------------------")
                print("Available:", data["available"])
                print("Occupied:", data["occupied"])

                # Upload to Firebase
                response = requests.put(
                    FIREBASE_URL + DATABASE_PATH,
                    json=data,
                    timeout=10
                )

                print("\nFirebase Response:", response.status_code)

                if response.ok:
                    print("Firebase updated successfully!")
                else:
                    print("Firebase update failed!")
                    print(response.text)

                print("======================================\n")

            except json.JSONDecodeError:
                continue

            except requests.RequestException as error:
                print("Firebase network error:", error)

    except serial.SerialException as error:

        print("Arduino connection error:", error)
        print("Check COM3 and close Arduino Serial Monitor.")

    except KeyboardInterrupt:

        print("\nSmartPark bridge stopped.")

    finally:

        if "arduino" in locals() and arduino.is_open:
            arduino.close()


if __name__ == "__main__":
    main()
