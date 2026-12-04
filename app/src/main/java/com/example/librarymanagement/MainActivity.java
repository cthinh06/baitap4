package com.example.librarymanagement;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    // Class dữ liệu Sách
    static class Book {
        String id;
        String title;
        String author;

        Book(String id, String title, String author) {
            this.id = id;
            this.title = title;
            this.author = author;
        }

        @NonNull
        @Override
        public String toString() {
            return id + " - " + title + " (" + author + ")";
        }
    }

    // Class dữ liệu Sinh viên
    static class Student {
        String id;
        String name;

        Student(String id, String name) {
            this.id = id;
            this.name = name;
        }

        @NonNull
        @Override
        public String toString() {
            return name + " (MSSV: " + id + ")";
        }
    }

    private final List<Book> allBooks = new ArrayList<>();
    private final List<Student> allStudents = new ArrayList<>();
    // Lưu danh sách sách đã mượn theo từng sinh viên
    private final Map<String, List<Book>> borrowedMap = new HashMap<>();
    private Student currentStudent;

    private EditText edtStudentName;
    private ListView lvBorrowedBooks, lvAllBooks, lvAllStudents;
    private TextView tvEmptyBooks;
    private LinearLayout layoutManage, layoutBooks, layoutStudents;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initData();
        initViews();
        refreshUI();
    }

    private void initData() {
        // Dữ liệu sách mẫu
        Book b1 = new Book("S01", "Sách 01", "Nguyễn Nhật Ánh");
        Book b2 = new Book("S02", "Sách 02", "Nam Cao");
        Book b3 = new Book("S03", "Lập trình Android cơ bản", "UTH Press");
        Book b4 = new Book("S04", "Cấu trúc dữ liệu & Giải thuật", "NXB Giáo Dục");
        allBooks.add(b1);
        allBooks.add(b2);
        allBooks.add(b3);
        allBooks.add(b4);

        // Dữ liệu sinh viên mẫu (giống hình mẫu)
        Student s1 = new Student("SV001", "Nguyen Van A");
        Student s2 = new Student("SV002", "Nguyen Thi B");
        Student s3 = new Student("SV003", "Tran Cao Thinh");
        allStudents.add(s1);
        allStudents.add(s2);
        allStudents.add(s3);

        // Nguyen Van A đang mượn Sách 01 và Sách 02
        List<Book> listA = new ArrayList<>();
        listA.add(b1);
        listA.add(b2);
        borrowedMap.put(s1.id, listA);

        // Nguyen Thi B đang mượn Sách 01
        List<Book> listB = new ArrayList<>();
        listB.add(b1);
        borrowedMap.put(s2.id, listB);

        // Tran Cao Thinh chưa mượn sách nào
        borrowedMap.put(s3.id, new ArrayList<>());

        currentStudent = s1;
    }

    private void initViews() {
        edtStudentName = findViewById(R.id.edtStudentName);
        lvBorrowedBooks = findViewById(R.id.lvBorrowedBooks);
        lvAllBooks = findViewById(R.id.lvAllBooks);
        lvAllStudents = findViewById(R.id.lvAllStudents);
        tvEmptyBooks = findViewById(R.id.tvEmptyBooks);

        layoutManage = findViewById(R.id.layoutManage);
        layoutBooks = findViewById(R.id.layoutBooks);
        layoutStudents = findViewById(R.id.layoutStudents);

        MaterialButton btnChangeStudent = findViewById(R.id.btnChangeStudent);
        MaterialButton btnAddBook = findViewById(R.id.btnAddBook);
        MaterialButton btnCreateBook = findViewById(R.id.btnCreateBook);
        MaterialButton btnCreateStudent = findViewById(R.id.btnCreateStudent);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        // 1. Nút "Thay đổi" sinh viên
        btnChangeStudent.setOnClickListener(v -> showSelectStudentDialog());

        // 2. Nút "Thêm" sách mượn cho sinh viên hiện tại
        btnAddBook.setOnClickListener(v -> showBorrowBookDialog());

        // 3. Thêm sách mới vào thư viện (Tab DS Sách)
        btnCreateBook.setOnClickListener(v -> showCreateBookDialog());

        // 4. Thêm sinh viên mới (Tab Sinh viên)
        btnCreateStudent.setOnClickListener(v -> showCreateStudentDialog());

        // 5. Chạm vào sách bất kỳ để xem thông tin chi tiết
        lvAllBooks.setOnItemClickListener((parent, view, position, id) -> {
            Book book = allBooks.get(position);
            new AlertDialog.Builder(this)
                    .setTitle("Thông tin sách")
                    .setMessage("Mã sách: " + book.id + "\nTên sách: " + book.title + "\nTác giả: " + book.author)
                    .setPositiveButton("Đóng", null)
                    .show();
        });

        // 6. Chuyển tab dưới đáy
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            layoutManage.setVisibility(id == R.id.nav_manage ? View.VISIBLE : View.GONE);
            layoutBooks.setVisibility(id == R.id.nav_books ? View.VISIBLE : View.GONE);
            layoutStudents.setVisibility(id == R.id.nav_students ? View.VISIBLE : View.GONE);
            return true;
        });
    }

    private void refreshUI() {
        edtStudentName.setText(currentStudent.name);

        List<Book> currentBorrowed = borrowedMap.get(currentStudent.id);
        if (currentBorrowed == null) currentBorrowed = new ArrayList<>();

        if (currentBorrowed.isEmpty()) {
            lvBorrowedBooks.setVisibility(View.GONE);
            tvEmptyBooks.setVisibility(View.VISIBLE);
        } else {
            lvBorrowedBooks.setVisibility(View.VISIBLE);
            tvEmptyBooks.setVisibility(View.GONE);
        }

        List<Book> finalBorrowed = currentBorrowed;
        ArrayAdapter<Book> borrowedAdapter = new ArrayAdapter<Book>(this, R.layout.item_book, finalBorrowed) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                if (convertView == null) {
                    convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_book, parent, false);
                }
                Book book = getItem(position);
                CheckBox cbBook = convertView.findViewById(R.id.cbBook);
                TextView tvBookTitle = convertView.findViewById(R.id.tvBookTitle);

                tvBookTitle.setText(book.title);
                cbBook.setOnCheckedChangeListener(null);
                cbBook.setChecked(true);

                // Bỏ tick checkbox = trả sách
                cbBook.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    if (!isChecked) {
                        finalBorrowed.remove(book);
                        Toast.makeText(MainActivity.this, "Đã trả: " + book.title, Toast.LENGTH_SHORT).show();
                        refreshUI();
                    }
                });

                // Bấm vào tên sách để xem thông tin sách
                tvBookTitle.setOnClickListener(v -> new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Thông tin sách")
                        .setMessage("Mã: " + book.id + "\nTên: " + book.title + "\nTác giả: " + book.author)
                        .setPositiveButton("OK", null)
                        .show());

                return convertView;
            }
        };
        lvBorrowedBooks.setAdapter(borrowedAdapter);

        // Cập nhật 2 tab còn lại
        lvAllBooks.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, allBooks));
        lvAllStudents.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, allStudents));
    }

    private void showSelectStudentDialog() {
        String[] names = new String[allStudents.size()];
        for (int i = 0; i < allStudents.size(); i++) {
            names[i] = allStudents.get(i).name + " (" + allStudents.get(i).id + ")";
        }
        new AlertDialog.Builder(this)
                .setTitle("Chọn sinh viên")
                .setItems(names, (dialog, which) -> {
                    currentStudent = allStudents.get(which);
                    refreshUI();
                })
                .show();
    }

    private void showBorrowBookDialog() {
        String[] bookNames = new String[allBooks.size()];
        boolean[] checkedItems = new boolean[allBooks.size()];
        List<Book> currentBorrowed = borrowedMap.get(currentStudent.id);

        for (int i = 0; i < allBooks.size(); i++) {
            Book b = allBooks.get(i);
            bookNames[i] = b.title + " - " + b.author;
            checkedItems[i] = currentBorrowed != null && currentBorrowed.contains(b);
        }

        new AlertDialog.Builder(this)
                .setTitle("Chọn sách mượn cho " + currentStudent.name)
                .setMultiChoiceItems(bookNames, checkedItems, (dialog, which, isChecked) -> {
                    Book selected = allBooks.get(which);
                    if (isChecked) {
                        if (!currentBorrowed.contains(selected)) currentBorrowed.add(selected);
                    } else {
                        currentBorrowed.remove(selected);
                    }
                })
                .setPositiveButton("Xác nhận", (dialog, which) -> refreshUI())
                .show();
    }

    private void showCreateBookDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 0);

        EditText edtTitle = new EditText(this);
        edtTitle.setHint("Tên sách (vd: Sách 05)");
        EditText edtAuthor = new EditText(this);
        edtAuthor.setHint("Tác giả");
        layout.addView(edtTitle);
        layout.addView(edtAuthor);

        new AlertDialog.Builder(this)
                .setTitle("Thêm sách mới")
                .setView(layout)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String title = edtTitle.getText().toString().trim();
                    String author = edtAuthor.getText().toString().trim();
                    if (!title.isEmpty()) {
                        String newId = "S0" + (allBooks.size() + 1);
                        allBooks.add(new Book(newId, title, author.isEmpty() ? "Chưa rõ" : author));
                        refreshUI();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showCreateStudentDialog() {
        EditText edtName = new EditText(this);
        edtName.setHint("Nhập họ tên sinh viên");
        new AlertDialog.Builder(this)
                .setTitle("Thêm sinh viên mới")
                .setView(edtName)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String name = edtName.getText().toString().trim();
                    if (!name.isEmpty()) {
                        String newId = "SV00" + (allStudents.size() + 1);
                        Student s = new Student(newId, name);
                        allStudents.add(s);
                        borrowedMap.put(s.id, new ArrayList<>());
                        refreshUI();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}