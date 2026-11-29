<?php

// The validation rules the admin and API use. Others fall back to English. Needs a native-speaker check.
return [
    'between' => ['numeric' => ':attribute треба да биде помеѓу :min и :max.'],
    'date' => ':attribute не е важечки датум.',
    'email' => ':attribute треба да биде важечка адреса за е-пошта.',
    'integer' => ':attribute треба да биде цел број.',
    'max' => [
        'numeric' => ':attribute не може да биде поголемо од :max.',
        'string' => ':attribute не може да има повеќе од :max знаци.',
    ],
    'min' => [
        'numeric' => ':attribute треба да биде најмалку :min.',
        'string' => ':attribute треба да има најмалку :min знаци.',
    ],
    'numeric' => ':attribute треба да биде број.',
    'required' => 'Пополнете го полето :attribute.',
    'required_with' => 'Пополнете го полето :attribute кога е внесено :values.',
    'string' => ':attribute треба да биде текст.',
    'unique' => ':attribute веќе се користи.',
    'url' => ':attribute треба да биде важечка веб-адреса.',
    'uuid' => ':attribute треба да биде важечки UUID.',
];
