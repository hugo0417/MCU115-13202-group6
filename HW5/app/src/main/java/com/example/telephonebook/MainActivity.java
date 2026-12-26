package com.example.telephonebook;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private static final String PREFS = "telephone_book";
    private static final String KEY_CONTACTS = "contacts";

    private final List<Contact> allContacts = new ArrayList<>();
    private ContactAdapter adapter;
    private EditText searchInput;
    private TextView countText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        searchInput = findViewById(R.id.searchInput);
        countText = findViewById(R.id.countText);
        RecyclerView recyclerView = findViewById(R.id.contactRecyclerView);
        Button addButton = findViewById(R.id.addButton);

        adapter = new ContactAdapter(this::deleteContact);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadContacts();
        if (allContacts.isEmpty()) {
            addSampleContacts();
            saveContacts();
        }
        refreshList("");

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                refreshList(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        addButton.setOnClickListener(v -> showAddDialog());
    }

    private void showAddDialog() {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        form.setPadding(pad, pad / 2, pad, 0);

        EditText nameInput = makeInput("請輸入姓名", form);
        EditText phoneInput = makeInput("請輸入電話", form);
        phoneInput.setInputType(android.text.InputType.TYPE_CLASS_PHONE);
        EditText emailInput = makeInput("請輸入 Email", form);
        emailInput.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);

        new AlertDialog.Builder(this)
                .setTitle("新增聯絡人")
                .setView(form)
                .setNegativeButton("取消", null)
                .setPositiveButton("確認新增", (dialog, which) -> {
                    String name = nameInput.getText().toString().trim();
                    String phone = phoneInput.getText().toString().trim();
                    String email = emailInput.getText().toString().trim();
                    if (name.isEmpty() || phone.isEmpty() || email.isEmpty()) {
                        Toast.makeText(this, "姓名、電話和 Email 都必須填寫", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    allContacts.add(0, new Contact(name, phone, email));
                    saveContacts();
                    searchInput.setText("");
                    refreshList("");
                    Toast.makeText(this, "新增成功", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private EditText makeInput(String hint, LinearLayout parent) {
        EditText input = new EditText(this);
        input.setHint(hint);
        input.setSingleLine(true);
        parent.addView(input, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        return input;
    }

    private void deleteContact(Contact contact) {
        new AlertDialog.Builder(this)
                .setTitle("刪除聯絡人")
                .setMessage("確定要刪除「" + contact.getName() + "」嗎？")
                .setNegativeButton("取消", null)
                .setPositiveButton("刪除", (dialog, which) -> {
                    allContacts.remove(contact);
                    saveContacts();
                    refreshList(searchInput.getText().toString());
                    Toast.makeText(this, "已刪除", Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void refreshList(String keyword) {
        String key = keyword.trim().toLowerCase(Locale.ROOT);
        List<Contact> filtered = new ArrayList<>();
        for (Contact c : allContacts) {
            if (c.getName().toLowerCase(Locale.ROOT).contains(key)
                    || c.getPhone().toLowerCase(Locale.ROOT).contains(key)
                    || c.getEmail().toLowerCase(Locale.ROOT).contains(key)) {
                filtered.add(c);
            }
        }
        adapter.setContacts(filtered);
        countText.setText("聯絡人：" + filtered.size() + " / " + allContacts.size());
    }

    private void saveContacts() {
        JSONArray array = new JSONArray();
        try {
            for (Contact c : allContacts) {
                JSONObject object = new JSONObject();
                object.put("name", c.getName());
                object.put("phone", c.getPhone());
                object.put("email", c.getEmail());
                array.put(object);
            }
            getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                    .putString(KEY_CONTACTS, array.toString()).apply();
        } catch (Exception e) {
            Toast.makeText(this, "儲存資料失敗", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadContacts() {
        String json = getSharedPreferences(PREFS, MODE_PRIVATE).getString(KEY_CONTACTS, "");
        if (json.isEmpty()) return;
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject object = array.getJSONObject(i);
                allContacts.add(new Contact(
                        object.optString("name"),
                        object.optString("phone"),
                        object.optString("email")));
            }
        } catch (Exception e) {
            allContacts.clear();
        }
    }

    private void addSampleContacts() {
        String[] names = {
            "王小明","陳美玲","林志豪","張雅婷","黃冠宇","李佳蓉","吳承翰","劉怡君","蔡宗翰","楊淑芬",
            "許家豪","鄭詠心","謝明哲","郭佩珊","洪子軒","曾婉婷","邱柏翰","廖思妤","周俊傑","徐若晴",
            "蘇柏宇","葉欣怡","莊凱翔","呂佳穎","江承恩","何宜庭","蕭宇翔","羅心瑜","高子翔","潘品妤"
        };
        for (int i = 0; i < names.length; i++) {
            String number = String.format(Locale.US, "0912%06d", i + 1);
            String email = "contact" + (i + 1) + "@example.com";
            allContacts.add(new Contact(names[i], number, email));
        }
    }
}
