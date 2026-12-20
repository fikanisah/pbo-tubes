<?php

$password = "admin123";

$hash = '$2y$12$5lOx0B.lE1SUOyXBG8/aoeTi2wMYapM.OFj5fUxAoiAF5.JkyypS6';

if (password_verify($password, $hash)) {
    echo "Password cocok";
} else {
    echo "Password tidak cocok";
}
