# SmartLibraryPlus

SmartLibraryPlus, Java dili kullanılarak geliştirilmiş, Hibernate ORM ve SQLite tabanlı
konsol uygulamasıdır. Proje, Nesneye Yönelik Programlama (OOP) prensipleri ve ORM
mantığını uygulamalı olarak göstermek amacıyla hazırlanmıştır.

## Proje Amacı
Bu projede JDBC kullanmadan, tamamen Hibernate ORM aracılığıyla veritabanı işlemleri
gerçekleştirilmiştir. Entity–Relationship yapıları annotation tabanlı olarak
modellenmiş, DAO katmanı kullanılarak CRUD işlemleri uygulanmıştır.

## Kullanılan Teknolojiler
- Java 17  
- Hibernate ORM  
- SQLite  
- Maven  

## Proje Yapısı
SmartLibraryPlus/
├── src/main/java/
│ ├── entity/
│ ├── dao/
│ ├── util/
│ └── app/
├── src/main/resources/
│ └── hibernate.cfg.xml
├── pom.xml
└── README.md

## Veritabanı ve İlişkiler
- **Book (Kitap):** Kitap bilgilerini ve durumunu (AVAILABLE / BORROWED) tutar.
- **Student (Öğrenci):** Öğrenci bilgilerini tutar. Bir öğrenci birden fazla ödünç alma
  kaydına sahip olabilir.
- **Loan (Ödünç):** Bir kitabın hangi öğrenci tarafından hangi tarihte alındığını tutar.

İlişkiler:
- Student – Loan : OneToMany  
- Loan – Student : ManyToOne  
- Loan – Book : OneToOne  

Veritabanı tabloları Hibernate tarafından otomatik olarak oluşturulmaktadır.

## Uygulama Menüsü
Uygulama çalıştırıldığında kullanıcıya aşağıdaki menü sunulur:

1. Kitap Ekle  
2. Kitapları Listele  
3. Öğrenci Ekle  
4. Öğrencileri Listele  
5. Kitap Ödünç Ver  
6. Ödünç Listesini Görüntüle  
7. Kitap Geri Teslim Al  
0. Çıkış  

## Çalışma Mantığı
- Kitap eklenirken durum otomatik olarak **AVAILABLE** olarak atanır.
- Ödünç verilmiş bir kitap tekrar ödünç verilemez.
- Kitap geri teslim edildiğinde durumu **AVAILABLE** olarak güncellenir.
- İade tarihi boş olan kayıtlar aktif ödünç olarak kabul edilir.

## Teslim Bilgileri
Ad Soyad:Karhan Efe Bayraktar 
Öğrenci Numarası: 20230108022
GitHub Repository Linki:  https://github.com/karhanefe/SmartLibraryPlus