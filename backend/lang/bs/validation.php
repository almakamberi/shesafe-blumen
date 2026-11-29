<?php

// Shared BCMS (Latin, ijekavian), also read by hr, sr_Latn and cnr.
// The validation rules the admin and API use. Others fall back to English. Needs a native-speaker check.
return [
    'between' => ['numeric' => 'Polje :attribute mora biti između :min i :max.'],
    'date' => 'Polje :attribute nije ispravan datum.',
    'email' => 'Polje :attribute mora biti ispravna adresa e-pošte.',
    'integer' => 'Polje :attribute mora biti cijeli broj.',
    'max' => [
        'numeric' => 'Polje :attribute ne može biti veće od :max.',
        'string' => 'Polje :attribute ne može imati više od :max znakova.',
    ],
    'min' => [
        'numeric' => 'Polje :attribute mora biti najmanje :min.',
        'string' => 'Polje :attribute mora imati najmanje :min znakova.',
    ],
    'numeric' => 'Polje :attribute mora biti broj.',
    'required' => 'Popunite polje :attribute.',
    'required_with' => 'Popunite polje :attribute kada je uneseno :values.',
    'string' => 'Polje :attribute mora biti tekst.',
    'unique' => 'Ovo polje (:attribute) se već koristi.',
    'url' => 'Polje :attribute mora biti ispravna web adresa.',
    'uuid' => 'Polje :attribute mora biti ispravan UUID.',
];
