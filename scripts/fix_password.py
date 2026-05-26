import mysql.connector
conn = mysql.connector.connect(host='127.0.0.1', port=43306, user='root', password='root123', database='mall_auth')
cur = conn.cursor()
hash_val = '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh'
cur.execute("UPDATE auth_user SET password = %s", (hash_val,))
conn.commit()
print(f'Updated {cur.rowcount} users')
cur.execute('SELECT id, username, password FROM auth_user')
for r in cur.fetchall():
    print(r)
cur.close()
conn.close()
