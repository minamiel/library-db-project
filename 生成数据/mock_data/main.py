import random
from datetime import datetime, timedelta


NUM_READERS = 2000       # 读者数
NUM_BOOKS = 1000         # 图书数
COPIES_PER_BOOK_MIN = 2  # 每本最少副本
COPIES_PER_BOOK_MAX = 5  # 每本最多副本

NUM_BORROWS = 3000       # 借阅记录数
NUM_RESERVES = 1500      # 预约记录数



def random_chinese_name():
    last_names = ['张', '李', '王', '赵', '刘', '陈', '杨', '黄', '吴', '周']
    first_names = ['伟', '芳', '秀英', '娜', '静', '敏', '丽', '强', '磊', '军', '洋', '勇', '俊']
    return random.choice(last_names) + random.choice(first_names)

def random_phone():
    return "13" + "".join(str(random.randint(0, 9)) for _ in range(9))

def random_id_card():
    return "".join(str(random.randint(0, 9)) for _ in range(18))

def random_gender():
    return random.choice(['M', 'F'])

def random_title(i):
    prefixes = ['数据库', 'Java', '操作系统', '网络', '算法', '人工智能', '软件工程', '数据结构']
    return random.choice(prefixes) + f"教材{i}"

def random_author():
    authors = ['王珊', '李刚', '谭浩强', '郝培强', '张三', '李四', '赵六', '高德纳', 'Martin']
    return random.choice(authors)

def random_publisher():
    pubs = ['高等教育出版社', '机械工业出版社', '人民邮电出版社', '清华大学出版社', '电子工业出版社']
    return random.choice(pubs)

def random_isbn(i):
    return "9787" + str(1000000000 + i)

def random_price():
    return round(random.uniform(20, 120), 2)

def random_location():
    floors = ['一楼', '二楼', '三楼']
    shelves = ['A架', 'B架', 'C架', 'D架', 'E架']
    cols = ['1列', '2列', '3列', '4列', '5列']
    return random.choice(floors) + random.choice(shelves) + random.choice(cols)

def random_date(start_year=2020, end_year=2024):
    start = datetime(start_year, 1, 1)
    end = datetime(end_year, 12, 31)
    delta = end - start
    d = start + timedelta(days=random.randint(0, delta.days))
    return d



def gen_readers(sql_lines):
    sql_lines.append("-- mock readers")
    for i in range(1, NUM_READERS + 1):
        name = random_chinese_name()
        gender = random_gender()
        phone = random_phone()
        id_card = random_id_card()
        register_date = random_date(2020, 2024).strftime('%Y-%m-%d')
        status = 'normal'

        sql_lines.append(
            "INSERT INTO reader(name, gender, phone, id_card, register_date, status) "
            f"VALUES ('{name}', '{gender}', '{phone}', '{id_card}', '{register_date}', '{status}');"
        )
    sql_lines.append("")


def gen_books_and_copies(sql_lines):
    # 生成 book
    sql_lines.append("-- mock books")
    for i in range(1, NUM_BOOKS + 1):
        title = random_title(i)
        author = random_author()
        publisher = random_publisher()
        year = random.randint(2000, 2024)
        isbn = random_isbn(i)
        price = random_price()
        category_id = random.randint(1, 10)

        sql_lines.append(
            "INSERT INTO book(title, author, publisher, publish_year, isbn, price, category_id) "
            f"VALUES ('{title}', '{author}', '{publisher}', {year}, '{isbn}', {price}, {category_id});"
        )

    sql_lines.append("")

    # 生成 book_copy
    sql_lines.append("-- mock book copies")
    copy_id_counter = 1   # 只用于内部记录最大 copy_id
    for book_id in range(1, NUM_BOOKS + 1):
        n = random.randint(COPIES_PER_BOOK_MIN, COPIES_PER_BOOK_MAX)
        for _ in range(n):
            loc = random_location()
            # 大部分 available，少部分 borrowed
            status = random.choice(['available'] * 4 + ['borrowed'])
            sql_lines.append(
                "INSERT INTO book_copy(book_id, location, status) "
                f"VALUES ({book_id}, '{loc}', '{status}');"
            )
            copy_id_counter += 1

    sql_lines.append("")
    # 返回最大 copy_id，给后面 borrow_record 随机范围用
    return copy_id_counter - 1


def gen_borrows_and_fines(sql_lines, max_reader_id, max_copy_id):
    sql_lines.append("-- mock borrow_record")
    overdue_info = []   # (borrow_index, reader_id, overdue_days)

    for i in range(1, NUM_BORROWS + 1):
        reader_id = random.randint(1, max_reader_id)
        copy_id = random.randint(1, max_copy_id)

        borrow_date = random_date(2023, 2024)
        due_date = borrow_date + timedelta(days=30)

        # 70% 已归还，30% 仍在借
        if random.random() < 0.7:
            # 已归还：一半按时、一半逾期
            if random.random() < 0.5:
                # 按时还
                return_date = borrow_date + timedelta(days=random.randint(1, 30))
                status = 'returned'
            else:
                # 逾期
                overdue_days = random.randint(1, 20)
                return_date = due_date + timedelta(days=overdue_days)
                status = 'returned'
                overdue_info.append((i, reader_id, overdue_days))
        else:
            # 仍在借
            return_date = None
            status = 'borrowed'

        bd_str = borrow_date.strftime('%Y-%m-%d')
        dd_str = due_date.strftime('%Y-%m-%d')
        rd_str = f"'{return_date.strftime('%Y-%m-%d')}'" if return_date else "NULL"

        sql_lines.append(
            "INSERT INTO borrow_record(reader_id, copy_id, borrow_date, due_date, return_date, status) "
            f"VALUES ({reader_id}, {copy_id}, '{bd_str}', '{dd_str}', {rd_str}, '{status}');"
        )

    sql_lines.append("")

    # 生成 fine_record
    sql_lines.append("-- mock fine_record")
    for borrow_index, reader_id, overdue_days in overdue_info:
        amount = round(max(1.0, overdue_days * 0.5), 2)
        created_time = datetime.now().strftime('%Y-%m-%d %H:%M:%S')
        status = random.choice(['unpaid', 'paid'])
        sql_lines.append(
            "INSERT INTO fine_record(borrow_id, reader_id, amount, created_time, status) "
            f"VALUES ({borrow_index}, {reader_id}, {amount}, '{created_time}', '{status}');"
        )

    sql_lines.append("")


def gen_reservations(sql_lines, max_reader_id, max_book_id):
    sql_lines.append("-- mock reservation")
    status_choices = ['active', 'completed', 'canceled']

    for i in range(1, NUM_RESERVES + 1):
        reader_id = random.randint(1, max_reader_id)
        book_id = random.randint(1, max_book_id)
        reservation_date = random_date(2023, 2024).strftime('%Y-%m-%d %H:%M:%S')
        status = random.choice(status_choices)

        sql_lines.append(
            "INSERT INTO reservation(reader_id, book_id, reservation_date, status) "
            f"VALUES ({reader_id}, {book_id}, '{reservation_date}', '{status}');"
        )

    sql_lines.append("")


def gen_staff(sql_lines):
    sql_lines.append("-- mock staff (少量手工数据)")
    sql_lines.append(
        "INSERT INTO staff(username, name, role, phone, status) VALUES "
        "('admin', '系统管理员', 'admin', '13800000000', 'active'),"
        "('clerk1', '前台小李', 'clerk', '13800000001', 'active'),"
        "('clerk2', '前台小王', 'clerk', '13800000002', 'active');"
    )
    sql_lines.append("")




def main():
    sql_lines = []

    sql_lines.append("USE library_db;")
    sql_lines.append("")

    gen_staff(sql_lines)

    # 大量读者
    gen_readers(sql_lines)

    # 图书 + 副本
    max_copy_id = gen_books_and_copies(sql_lines)

    # 借阅 + 罚款
    gen_borrows_and_fines(sql_lines, max_reader_id=NUM_READERS, max_copy_id=max_copy_id)

    # 预约
    gen_reservations(sql_lines, max_reader_id=NUM_READERS, max_book_id=NUM_BOOKS)

    # 写到文件
    with open("mock_data.sql", "w", encoding="utf-8") as f:
        for line in sql_lines:
            f.write(line + "\n")

    print("mock_data.sql 已生成")

if __name__ == "__main__":
    main()
