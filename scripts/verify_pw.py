import mysql.connector
import bcrypt

# Test if the existing hash matches "123456"
hash_from_sql = b'$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh'
password = b'123456'

print("Testing hash from SQL file...")
try:
    result = bcrypt.checkpw(password, hash_from_sql)
    print(f"Hash matches 123456: {result}")
except Exception as e:
    print(f"Error checking hash: {e}")

# Generate a new hash
print("\nGenerating new BCrypt hash for '123456'...")
salt = bcrypt.gensalt(rounds=10)
new_hash = bcrypt.hashpw(password, salt)
print(f"New hash: {new_hash.decode()}")

# Update database
conn = mysql.connector.connect(host='127.0.0.1', port=43306, user='root', password='root123', database='mall_auth')
cur = conn.cursor()
cur.execute("UPDATE auth_user SET password = %s WHERE id = 1", (new_hash.decode(),))
conn.commit()
print(f"Updated admin password: {cur.rowcount} row(s)")

# Verify
cur.execute("SELECT id, username FROM auth_user WHERE password = %s", (new_hash.decode(),))
r = cur.fetchone()
print(f"Verified: {r}")
cur.close()
conn.close()
