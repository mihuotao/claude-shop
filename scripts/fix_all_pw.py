import mysql.connector
import bcrypt

conn = mysql.connector.connect(host='127.0.0.1', port=43306, user='root', password='root123', database='mall_auth')
cur = conn.cursor()

password = b'123456'
salt = bcrypt.gensalt(rounds=10)
hash_val = bcrypt.hashpw(password, salt).decode()

cur.execute("UPDATE auth_user SET password = %s", (hash_val,))
conn.commit()
print(f'Updated {cur.rowcount} users')

cur.execute('SELECT id, username FROM auth_user')
for r in cur.fetchall():
    print(f'  {r[0]}: {r[1]}')
cur.close()
conn.close()
