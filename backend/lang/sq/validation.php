<?php

// The validation rules the admin and API use. Others fall back to English. Needs a native-speaker check.
return [
    'between' => ['numeric' => ':attribute duhet të jetë ndërmjet :min dhe :max.'],
    'date' => ':attribute nuk është datë e vlefshme.',
    'email' => ':attribute duhet të jetë adresë email e vlefshme.',
    'integer' => ':attribute duhet të jetë numër i plotë.',
    'max' => [
        'numeric' => ':attribute nuk mund të jetë më shumë se :max.',
        'string' => ':attribute nuk mund të ketë më shumë se :max shkronja.',
    ],
    'min' => [
        'numeric' => ':attribute duhet të jetë të paktën :min.',
        'string' => ':attribute duhet të ketë të paktën :min shkronja.',
    ],
    'numeric' => ':attribute duhet të jetë numër.',
    'required' => ':attribute duhet plotësuar.',
    'required_with' => ':attribute duhet plotësuar kur ka :values.',
    'string' => ':attribute duhet të jetë tekst.',
    'unique' => 'Ky :attribute është përdorur tashmë.',
    'url' => ':attribute duhet të jetë adresë interneti e vlefshme.',
    'uuid' => ':attribute duhet të jetë UUID i vlefshëm.',
];
