{{-- Language links under the sign-in form. Each language is named in its own language. --}}
<nav class="bl-language-links" aria-label="{{ __('Language') }}">
    @foreach (config('blumen.locales') as $code => $name)
        <a href="{{ route('admin.locale', $code) }}"
           lang="{{ str_replace('_', '-', $code) }}"
           @if (app()->getLocale() === $code) aria-current="true" @endif>{{ $name }}</a>
    @endforeach
</nav>
